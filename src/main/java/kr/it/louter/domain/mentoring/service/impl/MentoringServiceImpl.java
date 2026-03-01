package kr.it.louter.domain.mentoring.service.impl;

import com.openai.errors.UnauthorizedException;
import kr.it.louter.domain.auth.entity.Role;
import kr.it.louter.domain.auth.entity.User;
import kr.it.louter.domain.auth.exception.UserNotFoundException;
import kr.it.louter.domain.auth.repository.UserRepository;
import kr.it.louter.domain.mentoring.dto.request.CreateMentoringRequest;
import kr.it.louter.domain.mentoring.dto.request.UpdateMentoringRequest;
import kr.it.louter.domain.mentoring.dto.response.MentoringResponse;
import kr.it.louter.domain.mentoring.entity.Mentoring;
import kr.it.louter.domain.mentoring.entity.MentoringMember;
import kr.it.louter.domain.mentoring.exception.MentoringNotFoundException;
import kr.it.louter.domain.mentoring.repository.MentoringMemberRepository;
import kr.it.louter.domain.mentoring.repository.MentoringRepository;
import kr.it.louter.domain.mentoring.service.MentoringService;
import kr.it.louter.domain.post.exception.ForbiddenAccessException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MentoringServiceImpl implements MentoringService {

    private final MentoringRepository mentoringRepository;
    private final MentoringMemberRepository mentoringMemberRepository;
    private final UserRepository userRepository;

    // 멘토링 방 생성 및 멤버 등록
    @Override
    @Transactional
    public MentoringResponse createMentoring(CreateMentoringRequest request, User currentUser) {

        if (currentUser.getRole() == Role.MENTEE) {
            throw new ForbiddenAccessException("멘토만 방을 생성할 수 있습니다.");
        }

        List<User> invitedUsers = userRepository.findAllById(request.getMemberIds());

        // 이름 미입력시 자동 생성
        String name = resolveName(request.getMentoringName(), currentUser, invitedUsers);

        Mentoring mentoring = Mentoring.builder()
                .mentoringName(name)
                .build();

        mentoringRepository.save(mentoring);

        saveMember(mentoring, currentUser, convertToMentoringRole(currentUser.getRole()));

        invitedUsers.forEach(u -> saveMember(mentoring, u, convertToMentoringRole(u.getRole())));

        return MentoringResponse.from(mentoring);
    }

    // 내가 속한 멘토링 방 목록 조회
    @Override
    @Transactional(readOnly = true)
    public List<MentoringResponse> getMentorings(User currentUser) {
        return mentoringRepository.findAll()
                .stream()
                .map(MentoringResponse::from)
                .toList();
    }

    // 멘토링 방 멤버 조회(mentor, mentee 구분)
    @Override
    @Transactional(readOnly = true)
    public List<MentoringMember> getMembers(Long mentoringId, Role role) {
        Mentoring mentoring = mentoringRepository.findById(mentoringId)
                .orElseThrow(() -> new MentoringNotFoundException("해당 멘토링 방을 찾을 수 없습니다."));

        return mentoringMemberRepository.findAllByMentoringAndRole(mentoring, role);
    }

    // 멘토링 방 이름 수정
    @Override
    @Transactional
    public MentoringResponse updateMentoring(Long mentoringId, UpdateMentoringRequest request, User currentUser) {

        if (currentUser.getRole() == Role.MENTEE) {
            throw new ForbiddenAccessException("멘토만 방을 수정할 수 있습니다.");
        }

        Mentoring mentoring = mentoringRepository.findById(mentoringId)
                .orElseThrow(() -> new MentoringNotFoundException("해당 멘토링 방을 찾을 수 없습니다."));

        if (request.getMentoringName() != null && !request.getMentoringName().isBlank()) {
            mentoring.setMentoringName(request.getMentoringName());
        }

        // 현재 멤버 조회
        List<MentoringMember> currentMembers = mentoringMemberRepository.findAllByMentoring((mentoring));

        List<Long> currentMemberIds = currentMembers.stream()
                .map(m -> m.getUser().getUserId())
                .toList();

        // 멤버 추가
        List<Long> toAdd = request.getMemberIds().stream()
                .filter(id -> !currentMemberIds.contains(id))
                .toList();

        // 멤버 삭제
        List<Long> toDelete = currentMemberIds.stream()
                .filter(id -> !request.getMemberIds().contains(id))
                .toList();

        userRepository.findAllById(toAdd)
                .forEach(u -> saveMember(mentoring, u, convertToMentoringRole(u.getRole())));

        toDelete.forEach(userId ->
                mentoringMemberRepository.deleteByMentoringAndUser_UserId(mentoring, userId));

        mentoring.setMentoringName(request.getMentoringName());

        return MentoringResponse.from(mentoring);
    }

    // 멤버 내보내기
    @Override
    @Transactional
    public void deleteMember(Long mentoringId, Long userId, User currentUser) {
        Mentoring mentoring = mentoringRepository.findById(mentoringId)
                .orElseThrow(() -> new MentoringNotFoundException("해당 멘토링 방을 찾을 수 없습니다."));

        mentoringMemberRepository.deleteByMentoringAndUser_UserId(mentoring, userId);
    }

    // 멘토링 방 삭제 (멤버 전체 삭제 후 방 삭제)
    @Override
    @Transactional
    public void deleteMentoring(Long mentoringId) {
        Mentoring mentoring = mentoringRepository.findById(mentoringId)
                .orElseThrow(() -> new MentoringNotFoundException("해당 멘토링 방을 찾을 수 없습니다."));

        mentoringMemberRepository.deleteAll(
                mentoringMemberRepository.findAllByMentoringAndRole(mentoring, Role.MENTOR)
        );

        mentoringRepository.delete(mentoring);
    }

    private void saveMember(Mentoring mentoring, User user, Role role) {
        MentoringMember member = MentoringMember.builder()
                .mentoring(mentoring)
                .user(user)
                .role(role)
                .build();
    }

    // 방 이름 결정
    private String resolveName(String requestedName, User currentUser, List<User> invitedUsers) {
        if (requestedName != null && !requestedName.isBlank()) {
            return requestedName;
        }

        // 1:1 > 상대방 이름 / 여러명 > 이름 나열 (ex. 김가영, 김나영, 김다영 ...)
        if (invitedUsers.size() == 1) {
            return invitedUsers.get(0).getUserName();
        }
        return invitedUsers.stream()
                .map(User::getUserName)
                .collect(Collectors.joining(", "));
    }

    private Role convertToMentoringRole(Role role) {
        return switch (role) {
            case LEADER, MENTOR -> Role.MENTOR;
            case MENTEE -> Role.MENTEE;
        };
    }
}

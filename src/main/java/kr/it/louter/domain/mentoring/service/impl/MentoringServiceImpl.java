package kr.it.louter.domain.mentoring.service.impl;

import kr.it.louter.domain.auth.entity.Role;
import kr.it.louter.domain.auth.entity.User;
import kr.it.louter.domain.auth.exception.IncompleteRegistrationException;
import kr.it.louter.domain.auth.repository.UserRepository;
import kr.it.louter.domain.auth.service.AuthService;
import kr.it.louter.domain.file.service.FileService;
import kr.it.louter.domain.mentoring.dto.request.MentoringRequest;
import kr.it.louter.domain.mentoring.dto.response.MentoringMemberResponse;
import kr.it.louter.domain.mentoring.dto.response.MentoringResponse;
import kr.it.louter.domain.mentoring.entity.Mentoring;
import kr.it.louter.domain.mentoring.entity.MentoringMember;
import kr.it.louter.domain.mentoring.exception.MentoringNotFoundException;
import kr.it.louter.domain.mentoring.repository.MentoringFileRepository;
import kr.it.louter.domain.mentoring.repository.MentoringMemberRepository;
import kr.it.louter.domain.mentoring.repository.MentoringRepository;
import kr.it.louter.domain.mentoring.service.MentoringService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MentoringServiceImpl implements MentoringService {

    private final MentoringRepository mentoringRepository;
    private final MentoringMemberRepository mentoringMemberRepository;
    private final UserRepository userRepository;
    private final AuthService authService;
    private final MentoringFileRepository mentoringFileRepository;
    private final FileService fileService;

    @Override
    @Transactional
    public MentoringResponse createMentoring(MentoringRequest request) {
        User currentUser = authService.getCurrentUser();

        List<Long> invitedUserIds = request.getMemberIds()
                .stream()
                .filter(id -> !id.equals(currentUser.getUserId()))
                .distinct()
                .toList();

        List<User> invitedUsers = userRepository.findAllById(invitedUserIds);

        String name = resolveName(request.getMentoringName(), currentUser, invitedUsers);

        Mentoring mentoring = Mentoring.builder()
                .mentoringName(name)
                .build();

        mentoringRepository.save(mentoring);

        saveMember(mentoring, currentUser, convertToMentoringRole(currentUser.getRole()));

        invitedUsers.forEach(u -> saveMember(mentoring, u, convertToMentoringRole(u.getRole())));

        return MentoringResponse.from(mentoring);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MentoringResponse> getMentorings() {
        User currentUser = authService.getCurrentUser();

        return mentoringMemberRepository
                .findMentoringsByUserId(currentUser.getUserId())
                .stream()
                .map(MentoringResponse::from)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<MentoringMemberResponse> getMembers(Long mentoringId, Role role) {
        Mentoring mentoring = mentoringRepository.findById(mentoringId)
                .orElseThrow(() -> new MentoringNotFoundException("해당 멘토링 방을 찾을 수 없습니다."));

        return mentoringMemberRepository.findAllByMentoringAndRole(mentoring, role)
                .stream()
                .map(MentoringMemberResponse::from)
                .toList();
    }

    @Override
    @Transactional
    public MentoringResponse updateMentoring(Long mentoringId, MentoringRequest request) {
        User currentUser = authService.getCurrentUser();

        Mentoring mentoring = mentoringRepository.findById(mentoringId)
                .orElseThrow(() -> new MentoringNotFoundException("해당 멘토링 방을 찾을 수 없습니다."));

        if (request.getMentoringName() != null && !request.getMentoringName().isBlank()) {
            mentoring.setMentoringName(request.getMentoringName());
        }

        List<MentoringMember> currentMembers = mentoringMemberRepository.findAllByMentoring((mentoring));
        List<Long> currentMemberIds = currentMembers.stream()
                .map(m -> m.getUser().getUserId())
                .toList();

        List<Long> toAdd = request.getMemberIds().stream()
                .filter(id -> !currentMemberIds.contains(id))
                .toList();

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

    @Override
    @Transactional
    public void deleteMentoring(Long mentoringId) {
        Mentoring mentoring = mentoringRepository.findById(mentoringId)
                .orElseThrow(() -> new MentoringNotFoundException("해당 멘토링 방을 찾을 수 없습니다."));

        List<String> fileKeys = mentoringFileRepository.findFileUrlsByMentoringId(mentoringId);

        mentoringMemberRepository.deleteAll(
                mentoringMemberRepository.findAllByMentoring(mentoring)
        );

        mentoringRepository.delete(mentoring);
        fileService.deleteAfterCommit(fileKeys);
    }

    private void saveMember(Mentoring mentoring, User user, Role role) {
        MentoringMember member = MentoringMember.builder()
                .mentoring(mentoring)
                .user(user)
                .role(role)
                .build();
        mentoringMemberRepository.save(member);
    }

    private String resolveName(String requestedName, User currentUser, List<User> invitedUsers) {
        if (requestedName != null && !requestedName.isBlank()) {
            return requestedName;
        }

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
            case STUDENT -> throw new IncompleteRegistrationException("추가 정보 입력이 필요합니다.");
        };
    }
}

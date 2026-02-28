package kr.it.louter.domain.mentoring.service.impl;

import kr.it.louter.domain.auth.entity.Role;
import kr.it.louter.domain.auth.entity.User;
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

    @Override
    @Transactional
    public MentoringResponse createMentoring(CreateMentoringRequest request, User currentUser) {

        List<User> mentors = userRepository.findAllById(request.getMentorIds());
        List<User> mentees = userRepository.findAllById(request.getMenteeIds());

        String name = resolveName(request.getMentoringName(), currentUser, mentors, mentees);

        Mentoring mentoring = Mentoring.builder()
                .mentoringName(name)
                .build();

        mentoringRepository.save(mentoring);

        saveMember(mentoring, currentUser, request.getRole());

        return MentoringResponse.from(mentoring);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MentoringResponse> getMentorings(User currentUser) {
        return mentoringRepository.findAll()
                .stream()
                .map(MentoringResponse::from)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<MentoringMember> getMembers(Long mentoringId, Role role) {
        Mentoring mentoring = mentoringRepository.findById(mentoringId)
                .orElseThrow(() -> new MentoringNotFoundException("해당 멘토링 방을 찾을 수 없습니다."));

        return mentoringMemberRepository.findAllByMentoringAndRole(mentoring, role);
    }

    @Override
    @Transactional
    public MentoringResponse updateMentoringName(Long mentoringId, UpdateMentoringRequest request) {
        Mentoring mentoring = mentoringRepository.findById(mentoringId)
                .orElseThrow(() -> new MentoringNotFoundException("해당 멘토링 방을 찾을 수 없습니다."));

        mentoring.setMentoringName(request.getMentoringName());

        return MentoringResponse.from(mentoring);
    }

    @Override
    @Transactional
    public void deleteMember(Long mentoringId, Long userId) {
        Mentoring mentoring = mentoringRepository.findById(mentoringId)
                .orElseThrow(() -> new MentoringNotFoundException("해당 멘토링 방을 찾을 수 없습니다."));

        mentoringMemberRepository.deleteByMentoringAndUser_UserId(mentoring, userId);
    }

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

    private String resolveName(String requestedName, User currentUser, List<User> mentors, List<User> mentees) {
        List<User> allOthers = new ArrayList<>();
        allOthers.addAll(mentors);
        allOthers.addAll(mentees);
        allOthers.removeIf(u -> u.getUserId().equals(currentUser.getUserId()));

        if (allOthers.size() == 1) {
            return allOthers.get(0).getUserName();
        }

        return allOthers.stream()
                .map(User::getUserName)
                .collect(Collectors.joining(", "));
    }
}

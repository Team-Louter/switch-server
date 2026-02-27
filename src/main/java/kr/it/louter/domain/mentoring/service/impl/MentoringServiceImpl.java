package kr.it.louter.domain.mentoring.service.impl;

import kr.it.louter.domain.auth.entity.User;
import kr.it.louter.domain.auth.repository.UserRepository;
import kr.it.louter.domain.mentoring.dto.request.CreateMentoringRequest;
import kr.it.louter.domain.mentoring.dto.response.MentoringResponse;
import kr.it.louter.domain.mentoring.repository.MentoringMemberRepository;
import kr.it.louter.domain.mentoring.repository.MentoringRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MentoringServiceImpl {

    private final MentoringRepository mentoringRepository;
    private final MentoringMemberRepository mentoringMemberRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public MentoringResponse createMentoring(CreateMentoringRequest request, User currentUser) {
        List<User> mentors = userRepository.findById(request.getMentorIds());
        List<User> mentees = userRepository.findById(request.getMenteeIds());
    }
}

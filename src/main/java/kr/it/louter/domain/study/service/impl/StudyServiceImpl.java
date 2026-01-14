package kr.it.louter.domain.study.service.impl;

import kr.it.louter.domain.auth.entity.Role;
import kr.it.louter.domain.auth.entity.User;
import kr.it.louter.domain.auth.jwt.JwtUtil;
import kr.it.louter.domain.auth.repository.UserRepository;
import kr.it.louter.domain.study.dto.request.CreateStudyRequest;
import kr.it.louter.domain.study.dto.request.UpdateStudyRequest;
import kr.it.louter.domain.study.dto.response.StudyResponse;
import kr.it.louter.domain.study.entity.Study;
import kr.it.louter.domain.study.exception.ForbiddenException;
import kr.it.louter.domain.study.exception.StudyNotFoundException;
import kr.it.louter.domain.study.exception.UserNotFoundException;
import kr.it.louter.domain.study.repository.StudyRepository;
import kr.it.louter.domain.study.service.StudyService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class StudyServiceImpl implements StudyService {
    private final StudyRepository studyRepository;
    private final JwtUtil jwtUtil;
    private final UserRepository userRepository;


    @Override
    @Transactional
    public void createStudy(CreateStudyRequest request) {
        Study study = Study.builder()
                .title(request.getTitle())
                .content(request.getContent())
                .build();

        studyRepository.save(study);
    }

    @Override
    @PreAuthorize("hasAnyRole('MENTOR', 'LEADER')")
    @Transactional(readOnly = true)
    public List<StudyResponse> getStudies() {
        return studyRepository.findAll().stream()
                .map(StudyResponse::from)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public StudyResponse getStudy(Long studyId) {
        Study study = studyRepository.findById(studyId)
                .orElseThrow(() -> new StudyNotFoundException("해당 학습일지가 존재하지 않습니다."));

        return StudyResponse.from(study);
    }

    @Override
    @Transactional
    public void updateStudy(Long studyId, UpdateStudyRequest request) {
        Study study = studyRepository.findById(studyId)
                .orElseThrow(() -> new StudyNotFoundException("해당 학습일지가 존재하지 않습니다."));

        study.setTitle(request.getTitle());
        study.setContent(request.getContent());

        studyRepository.save(study);
    }

    @Override
    @Transactional
    public void deleteStudy(Long studyId) {
        studyRepository.deleteById(studyId);
    }

}

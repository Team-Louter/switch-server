package kr.it.louter.domain.study.service.impl;

import kr.it.louter.domain.auth.entity.User;
import kr.it.louter.domain.auth.service.AuthService;
import kr.it.louter.domain.study.dto.request.StudyRequest;
import kr.it.louter.domain.study.dto.response.AiSummaryResponse;
import kr.it.louter.domain.study.dto.response.StudyResponse;
import kr.it.louter.domain.study.entity.Study;
import kr.it.louter.domain.study.exception.ForbiddenAccessException;
import kr.it.louter.domain.study.exception.InvalidFullContentException;
import kr.it.louter.domain.study.exception.StudyNotFoundException;
import kr.it.louter.domain.study.repository.StudyRepository;
import kr.it.louter.domain.study.service.AiSummaryService;
import kr.it.louter.domain.study.service.StudyService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class StudyServiceImpl implements StudyService {
    private final StudyRepository studyRepository;
    private final AuthService authService;
    private final AiSummaryService aiSummaryService;

    public String buildFullContent(String ownContent, String clubContent) {
        if (ownContent == null && clubContent == null) {
            throw new InvalidFullContentException("개인 학습일지와 동아리 학습일지 중 하나는 작성해야 합니다.");
        }

        if (ownContent == null) return clubContent;
        if (clubContent == null) return ownContent;
        else return ownContent + clubContent;
    }

    @Override
    @Transactional
    public StudyResponse createStudy(StudyRequest request) {
        User currentUser = authService.getCurrentUser();

        String fullContent = buildFullContent(request.getOwnContent(), request.getClubContent());
        AiSummaryResponse aiResponse = aiSummaryService.summarizeStudyLog(fullContent);


        Study study = Study.builder()
                .user(currentUser)
                .month(request.getMonth())
                .weekNumber(request.getWeekNumber())
                .title(request.getTitle())
                .ownContent(request.getOwnContent())
                .clubContent(request.getClubContent())
                .fullContent(fullContent)
                .summary(aiResponse.getSummary())
                .build();

        studyRepository.save(study);
        return StudyResponse.from(study);
    }

    @Override
    @Transactional(readOnly = true)
    public List<StudyResponse> getStudies() {
        return studyRepository.findAll().stream()
                .map(StudyResponse::from)
                .toList();
    }

    @Override
    @Transactional
    public List<StudyResponse> getMyStudies() {
        User currentUser = authService.getCurrentUser();

        return studyRepository.findAllByUserOrderByMonthAscWeekNumberAsc(currentUser)
                .stream()
                .map(StudyResponse::from)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public StudyResponse getStudy(Long studyId) {
        User currentUser = authService.getCurrentUser();
        Study study = studyRepository.findById(studyId)
                .orElseThrow(() -> new StudyNotFoundException("해당 학습일지가 존재하지 않습니다."));

        if (!study.getUser().equals(currentUser)) {
            throw new ForbiddenAccessException("권한이 없습니다.");
        }

        boolean isAuthor = study.getUser().equals(currentUser);
        boolean isPrivileged = currentUser.getRole().name().equals("MENTOR") || currentUser.getRole().name().equals("LEADER");

        if (!isAuthor && !isPrivileged) {
            throw new ForbiddenAccessException("권한이 없습니다.");
        }
        return StudyResponse.from(study);
    }

    @Override
    @Transactional
    public StudyResponse updateStudy(Long studyId, StudyRequest request) {
        User currentUser = authService.getCurrentUser();
        Study study = studyRepository.findById(studyId)
                .orElseThrow(() -> new StudyNotFoundException("해당 학습일지가 존재하지 않습니다."));

        if (!study.getUser().equals(currentUser)) {
            throw new ForbiddenAccessException("권한이 없습니다.");
        }

        String fullContent = buildFullContent(request.getOwnContent(), request.getClubContent());
        AiSummaryResponse aiResponse = aiSummaryService.summarizeStudyLog(request.getClubContent());

        study.setTitle(request.getTitle());
        study.setOwnContent(request.getOwnContent());
        study.setClubContent(request.getClubContent());
        study.setFullContent(fullContent);
        study.updateSummary(aiResponse.getSummary());

        return StudyResponse.from(study);
    }

    @Override
    @Transactional
    public void deleteStudy(Long studyId) {
        User currentUser = authService.getCurrentUser();
        Study study = studyRepository.findById(studyId)
                .orElseThrow(() -> new StudyNotFoundException("해당 학습일지가 존재하지 않습니다."));

        if (!study.getUser().getUserId().equals(currentUser.getUserId())) {
            throw new ForbiddenAccessException("권한이 없습니다.");
        }

        studyRepository.deleteById(studyId);
    }
}

package kr.it.louter.domain.study.service;

import kr.it.louter.domain.study.dto.request.StudyRequest;
import kr.it.louter.domain.study.dto.response.StudyResponse;
import kr.it.louter.domain.study.dto.response.StudySubmissionResponse;

import java.util.List;

public interface StudyService {

    String buildFullContent(String ownContent, String clubContent);

    StudyResponse createStudy(StudyRequest request);

    List<StudyResponse> getStudies();

    List<StudyResponse> getMyStudies();

    List<StudySubmissionResponse> getSubmissionStatuses(Integer year, Integer month, Integer weekNumber);

    StudySubmissionResponse getMySubmissionStatus(Integer year, Integer month, Integer weekNumber);

    StudyResponse getMyStudyByWeek(Integer year, Integer month, Integer weekNumber);

    StudyResponse getStudy(Long studyId);

    StudyResponse updateStudy(Long studyId, StudyRequest request);

    void deleteStudy(Long studyId);

}

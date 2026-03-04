package kr.it.louter.domain.study.service;

import kr.it.louter.domain.study.dto.request.CreateStudyRequest;
import kr.it.louter.domain.study.dto.request.UpdateStudyRequest;
import kr.it.louter.domain.study.dto.response.StudyResponse;

import java.util.List;

public interface StudyService {
    StudyResponse createStudy(CreateStudyRequest request);

    List<StudyResponse> getStudies();

    List<StudyResponse> getMyStudies();

    StudyResponse getStudy(Long studyId);

    StudyResponse updateStudy(Long studyId, UpdateStudyRequest request);

    void deleteStudy(Long studyId);

}

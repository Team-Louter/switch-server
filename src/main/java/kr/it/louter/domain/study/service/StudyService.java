package kr.it.louter.domain.study.service;

import kr.it.louter.domain.study.dto.request.CreateStudyRequest;
import kr.it.louter.domain.study.dto.request.UpdateStudyRequest;
import kr.it.louter.domain.study.dto.response.StudyResponse;
import kr.it.louter.domain.study.entity.Study;

import java.util.List;

public interface StudyService {
    StudyResponse createStudy(CreateStudyRequest request);

    List<StudyResponse> getStudies();

    StudyResponse getStudy(Long studyId);

    StudyResponse updateStudy(Long studyId, UpdateStudyRequest request);

    void deleteStudy(Long studyId);

}

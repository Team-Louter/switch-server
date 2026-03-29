package kr.it.louter.domain.study.service;

import kr.it.louter.domain.study.dto.request.StudyRequest;
import kr.it.louter.domain.study.dto.response.StudyResponse;

import java.util.List;

public interface StudyService {

    String buildFullContent(String ownContent, String clubContent);

    StudyResponse createStudy(StudyRequest request);

    List<StudyResponse> getStudies();

    List<StudyResponse> getMyStudies();

    StudyResponse getStudy(Long studyId);

    StudyResponse updateStudy(Long studyId, StudyRequest request);

    void deleteStudy(Long studyId);

}

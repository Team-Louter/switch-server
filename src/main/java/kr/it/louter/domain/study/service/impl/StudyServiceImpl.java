package kr.it.louter.domain.study.service.impl;

import kr.it.louter.domain.study.dto.request.CreateStudyRequest;
import kr.it.louter.domain.study.repository.StudyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class StudyServiceImpl {
    private final StudyRepository studyRepository;

    @Override
    public void addStudy(CreateStudyRequest request) {

    }
}

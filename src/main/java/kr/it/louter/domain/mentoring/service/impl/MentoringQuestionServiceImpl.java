package kr.it.louter.domain.mentoring.service.impl;

import kr.it.louter.domain.auth.entity.User;
import kr.it.louter.domain.auth.service.AuthService;
import kr.it.louter.domain.file.service.FileService;
import kr.it.louter.domain.mentoring.dto.request.CreateQuestionRequest;
import kr.it.louter.domain.mentoring.dto.request.UpdateQuestionRequest;
import kr.it.louter.domain.mentoring.dto.response.QuestionResponse;
import kr.it.louter.domain.mentoring.entity.*;
import kr.it.louter.domain.mentoring.exception.MentoringNotFoundException;
import kr.it.louter.domain.mentoring.exception.MentoringQuestionNotFoundException;
import kr.it.louter.domain.mentoring.repository.MentoringFileRepository;
import kr.it.louter.domain.mentoring.repository.MentoringMessageRepository;
import kr.it.louter.domain.mentoring.repository.MentoringQuestionRepository;
import kr.it.louter.domain.mentoring.repository.MentoringRepository;
import kr.it.louter.domain.mentoring.service.MentoringQuestionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MentoringQuestionServiceImpl implements MentoringQuestionService {

    private final MentoringQuestionRepository mentoringQuestionRepository;
    private final MentoringRepository mentoringRepository;
    private final MentoringFileRepository mentoringFileRepository;
    private final FileService fileService;
    private final MentoringMessageRepository mentoringMessageRepository;
    private final AuthService authService;

    // 질문 생성 및 파일 첨부
    @Override
    @Transactional
    public QuestionResponse createQuestion(CreateQuestionRequest request, List<MultipartFile> files) {
        User user = authService.getCurrentUser();

        Mentoring mentoring = mentoringRepository.findById(request.getMentoringId())
                .orElseThrow(() -> new MentoringNotFoundException("해당 멘토링 방을 찾을 수 없습니다."));

        MentoringQuestion question = MentoringQuestion.builder()
                .mentoring(mentoring)
                .user(user)
                .title(request.getTitle())
                .content(request.getContent())
                .build();

        mentoringQuestionRepository.save(question);

        // 파일 존재 시 url 저장
        List<String> fileUrls = new ArrayList<>();
        if (files != null && !files.isEmpty()) {
            for (MultipartFile file : files) {
                String storedFileName = fileService.storeFile(file);
                String fileUrl = "/api/files/download/" + storedFileName;

                MentoringFile mentoringFile = MentoringFile.builder()
                        .targetType(Target.QUESTION)
                        .targetId(question.getQuestionId())
                        .fileUrl(fileUrl)
                        .fileName(file.getOriginalFilename())
                        .fileType(file.getContentType())
                        .fileSize(file.getSize())
                        .build();

                mentoringFileRepository.save(mentoringFile);
                fileUrls.add(fileUrl);
            }
        }
        return QuestionResponse.from(question, fileUrls);
    }

    // 전체 질문 목록 조회
    @Override
    @Transactional(readOnly = true)
    public List<QuestionResponse> getQuestions() {
        return mentoringQuestionRepository.findAll()
                .stream()
                .map(question -> {
                    List<String> urls = mentoringFileRepository
                            .findAllByTargetTypeAndTargetId(Target.QUESTION, question.getQuestionId())
                            .stream()
                            .map(MentoringFile::getFileUrl)
                            .toList();
                    return QuestionResponse.from(question, urls);
                })
                .toList();
    }

    // 질문 개별 조회
    @Override
    @Transactional(readOnly = true)
    public QuestionResponse getQuestion(Long questionId) {
        MentoringQuestion question = mentoringQuestionRepository.findById(questionId)
                .orElseThrow(() -> new MentoringQuestionNotFoundException("해당 질문을 찾을 수 없습니다."));

        List<String> urls = mentoringFileRepository.findAllByTargetTypeAndTargetId(Target.QUESTION, questionId)
                .stream()
                .map(MentoringFile::getFileUrl)
                .toList();

        return QuestionResponse.from(question, urls);
    }

    // 질문 수정 (파일은 수정 불가)
    @Override
    @Transactional
    public QuestionResponse updateQuestion(Long questionId, UpdateQuestionRequest request) {
        MentoringQuestion question = mentoringQuestionRepository.findById(questionId)
                .orElseThrow(() -> new MentoringQuestionNotFoundException("해당 질문을 찾을 수 없습니다."));

        question.setTitle(request.getTitle());
        question.setContent(request.getContent());

        List<String> urls = mentoringFileRepository.findAllByTargetTypeAndTargetId(Target.QUESTION, questionId)
                .stream()
                .map(MentoringFile::getFileUrl)
                .toList();

        return QuestionResponse.from(question, urls);
    }

    // 질문 삭제
    @Override
    @Transactional
    public void deleteQuestion(Long questionId) {
        MentoringQuestion question = mentoringQuestionRepository.findById(questionId)
                .orElseThrow(() -> new MentoringQuestionNotFoundException("해당 질문을 찾을 수 없습니다."));

        mentoringMessageRepository.deleteAllByQuestion(question);

        mentoringFileRepository.deleteAllByTargetTypeAndTargetId(Target.QUESTION, questionId);

        mentoringQuestionRepository.delete(question);
    }

    // 질문 상태 변경
    @Override
    @Transactional
    public void updateStatus(Long questionId, Status status) {
        MentoringQuestion question = mentoringQuestionRepository.findById(questionId)
                .orElseThrow(() -> new MentoringQuestionNotFoundException("해당 질문을 찾을 수 없습니다."));
        question.setStatus(status);
    }

    // 특정 멘티의 질문 조회
    @Override
    @Transactional(readOnly = true)
    public List<QuestionResponse> getQuestionsByMentee(Long mentoringId, Long userId) {
        return mentoringQuestionRepository
                .findAllByMentoring_MentoringIdAndUser_UserId(mentoringId, userId)
                .stream()
                .map(question -> {
                    List<String> urls = mentoringFileRepository
                            .findAllByTargetTypeAndTargetId(Target.QUESTION, question.getQuestionId())
                            .stream()
                            .map(MentoringFile::getFileUrl)
                            .toList();

                    return QuestionResponse.from(question, urls);
                })
                .toList();
    }
}

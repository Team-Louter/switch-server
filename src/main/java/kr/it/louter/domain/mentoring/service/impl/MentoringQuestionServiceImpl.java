package kr.it.louter.domain.mentoring.service.impl;

import kr.it.louter.domain.auth.entity.User;
import kr.it.louter.domain.auth.service.AuthService;
import kr.it.louter.domain.mentoring.dto.request.CreateQuestionRequest;
import kr.it.louter.domain.mentoring.dto.request.UpdateQuestionRequest;
import kr.it.louter.domain.mentoring.dto.response.MentoringQuestionResponse;
import kr.it.louter.domain.mentoring.entity.*;
import kr.it.louter.domain.mentoring.exception.MentoringNotFoundException;
import kr.it.louter.domain.mentoring.exception.MentoringQuestionNotFoundException;
import kr.it.louter.domain.mentoring.repository.MentoringMemberRepository;
import kr.it.louter.domain.mentoring.repository.MentoringMessageRepository;
import kr.it.louter.domain.mentoring.repository.MentoringQuestionRepository;
import kr.it.louter.domain.mentoring.repository.MentoringRepository;
import kr.it.louter.domain.mentoring.service.MentoringQuestionService;
import kr.it.louter.domain.notification.entity.NotiType;
import kr.it.louter.domain.notification.service.EmailNotificationService;
import kr.it.louter.domain.notification.service.InAppNotificationService;
import kr.it.louter.domain.notification.service.PushNotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MentoringQuestionServiceImpl implements MentoringQuestionService {

    private final MentoringQuestionRepository mentoringQuestionRepository;
    private final MentoringRepository mentoringRepository;
    private final MentoringMessageRepository mentoringMessageRepository;
    private final AuthService authService;
    private final PushNotificationService pushNotificationService;
    private final MentoringMemberRepository mentoringMemberRepository;
    private final InAppNotificationService inAppNotificationService;
    private final EmailNotificationService emailNotificationService;

    // 질문 생성 및 파일 첨부
    @Override
    @Transactional
    public MentoringQuestionResponse createQuestion(CreateQuestionRequest request) {
        User user = authService.getCurrentUser();

        Mentoring mentoring = mentoringRepository.findById(request.getMentoringId())
                .orElseThrow(() -> new MentoringNotFoundException("해당 멘토링 방을 찾을 수 없습니다."));

        MentoringQuestion question = MentoringQuestion.builder()
                .mentoring(mentoring)
                .user(user)
                .title(request.getTitle())
                .content(request.getContent())
                .build();

        // 파일 존재 시 url 저장
        List<MentoringFile> mentoringFiles = request.getFiles() == null
                ? List.of()
                : request.getFiles().stream()
                .map(f -> MentoringFile.builder()
                        .fileUrl(f.getFileUrl())
                        .fileName(f.getFileName())
                        .fileType(f.getFileType())
                        .fileSize(f.getFileSize())
                        .targetType(f.getTargetType())
                        .targetId(f.getTargetId())
                        .question(question)
                        .build())
                .toList();

        question.setFiles(mentoringFiles);
        mentoringQuestionRepository.save(question);

        mentoringMemberRepository.findAllByMentoring(mentoring)
                .stream()
                .map(MentoringMember::getUser)
                .filter(receiver -> !receiver.getUserId().equals(user.getUserId()))
                .forEach(receiver -> {pushNotificationService.send(
                        receiver,
                        "새 멘토링 질문이 등록되었습니다.",
                        question.getTitle());
                    inAppNotificationService.save(receiver,
                            NotiType.MENTORING,
                            "새 멘토링 질문이 등록되었습니다.",
                            question.getTitle());
                    emailNotificationService.send(receiver,
                            "새 멘토링 질문이 등록되었습니다.",
                            question.getTitle());
                });

        return MentoringQuestionResponse.from(question);
    }

    // 전체 질문 목록 조회
    @Override
    @Transactional(readOnly = true)
    public List<MentoringQuestionResponse> getQuestions() {
        return mentoringQuestionRepository.findAll()
                .stream()
                .map(MentoringQuestionResponse::from)
                .toList();
    }

    // 질문 개별 조회
    @Override
    @Transactional(readOnly = true)
    public MentoringQuestionResponse getQuestion(Long questionId) {
        MentoringQuestion question = mentoringQuestionRepository.findById(questionId)
                .orElseThrow(() -> new MentoringQuestionNotFoundException("해당 질문을 찾을 수 없습니다."));

        return MentoringQuestionResponse.from(question);
    }

    // 질문 수정
    @Override
    @Transactional
    public MentoringQuestionResponse updateQuestion(Long questionId, UpdateQuestionRequest request) {
        MentoringQuestion question = mentoringQuestionRepository.findById(questionId)
                .orElseThrow(() -> new MentoringQuestionNotFoundException("해당 질문을 찾을 수 없습니다."));

        question.setTitle(request.getTitle());
        question.setContent(request.getContent());

        List<MentoringFile> mentoringFiles = request.getFiles() == null
                ? List.of()
                : request.getFiles().stream()
                .map(f -> MentoringFile.builder()
                        .fileUrl(f.getFileUrl())
                        .fileName(f.getFileName())
                        .fileType(f.getFileType())
                        .fileSize(f.getFileSize())
                        .targetType(f.getTargetType())
                        .targetId(f.getTargetId())
                        .question(question)
                        .build())
                .toList();

        return MentoringQuestionResponse.from(question);
    }

    // 질문 삭제
    @Override
    @Transactional
    public void deleteQuestion(Long questionId) {
        MentoringQuestion question = mentoringQuestionRepository.findById(questionId)
                .orElseThrow(() -> new MentoringQuestionNotFoundException("해당 질문을 찾을 수 없습니다."));

        mentoringMessageRepository.deleteAllByQuestion(question);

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
    public List<MentoringQuestionResponse> getQuestionsByMentee(Long mentoringId, Long userId) {
        return mentoringQuestionRepository
                .findAllByMentoring_MentoringIdAndUser_UserId(mentoringId, userId)
                .stream()
                .map(MentoringQuestionResponse::from)
                .toList();
    }
}

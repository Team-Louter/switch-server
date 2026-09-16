package kr.it.louter.domain.mentoring.service.impl;

import kr.it.louter.domain.auth.entity.User;
import kr.it.louter.domain.auth.service.AuthService;
import kr.it.louter.domain.file.service.FileService;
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
import kr.it.louter.domain.notification.entity.NotificationTargetType;
import kr.it.louter.domain.notification.service.NotiDispatchService;
import kr.it.louter.domain.notification.service.NotificationContext;
import kr.it.louter.domain.point.entity.PointType;
import kr.it.louter.domain.point.service.PointService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
public class MentoringQuestionServiceImpl implements MentoringQuestionService {

    private final MentoringQuestionRepository mentoringQuestionRepository;
    private final MentoringRepository mentoringRepository;
    private final MentoringMessageRepository mentoringMessageRepository;
    private final AuthService authService;
    private final MentoringMemberRepository mentoringMemberRepository;
    private final NotiDispatchService notiDispatchService;
    private final FileService fileService;
    private final PointService pointService;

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

        List<MentoringFile> mentoringFiles = request.getFiles() == null
                ? List.of()
                : request.getFiles().stream()
                .map(f -> MentoringFile.builder()
                        .fileUrl(fileService.normalizeStorageValue(f.getFileUrl(), "files"))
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
        pointService.grantPoint(
                user.getUserId(),
                PointType.MENTORING_QUESTION_CREATED,
                question.getQuestionId()
        );

        NotificationContext notificationContext = NotificationContext.actor(
                user,
                NotificationTargetType.MENTORING_QUESTION,
                question.getQuestionId(),
                mentoring.getMentoringId()
        );

        mentoringMemberRepository.findAllByMentoring(mentoring)
                .stream()
                .map(MentoringMember::getUser)
                .filter(receiver -> !receiver.getUserId().equals(user.getUserId()))
                .forEach(receiver -> notiDispatchService.send(
                            receiver,
                            NotiType.MENTORING,
                            "새 멘토링 질문이 등록되었습니다",
                            question.getContent(),
                            notificationContext
                        ));

        return MentoringQuestionResponse.from(question, fileService::resolveFileUrl);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MentoringQuestionResponse> getQuestions() {
        return mentoringQuestionRepository.findAll()
                .stream()
                .map(question -> MentoringQuestionResponse.from(question, fileService::resolveFileUrl))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public MentoringQuestionResponse getQuestion(Long questionId) {
        MentoringQuestion question = mentoringQuestionRepository.findById(questionId)
                .orElseThrow(() -> new MentoringQuestionNotFoundException("해당 질문을 찾을 수 없습니다."));

        return MentoringQuestionResponse.from(question, fileService::resolveFileUrl);
    }

    @Override
    @Transactional
    public MentoringQuestionResponse updateQuestion(Long questionId, UpdateQuestionRequest request) {
        MentoringQuestion question = mentoringQuestionRepository.findById(questionId)
                .orElseThrow(() -> new MentoringQuestionNotFoundException("해당 질문을 찾을 수 없습니다."));

        question.setTitle(request.getTitle());
        question.setContent(request.getContent());

        if (request.getFiles() != null) {
            List<String> oldFileKeys = question.getFiles().stream()
                    .map(MentoringFile::getFileUrl)
                    .toList();

            List<MentoringFile> mentoringFiles = request.getFiles().stream()
                    .map(f -> MentoringFile.builder()
                            .fileUrl(fileService.normalizeStorageValue(f.getFileUrl(), "files"))
                            .fileName(f.getFileName())
                            .fileType(f.getFileType())
                            .fileSize(f.getFileSize())
                            .targetType(f.getTargetType())
                            .targetId(f.getTargetId())
                            .question(question)
                            .build())
                    .toList();

            Set<String> retainedKeys = mentoringFiles.stream()
                    .map(MentoringFile::getFileUrl)
                    .collect(Collectors.toSet());

            question.getFiles().clear();
            question.getFiles().addAll(mentoringFiles);

            List<String> removedKeys = oldFileKeys.stream()
                    .filter(key -> !retainedKeys.contains(key))
                    .toList();

            fileService.deleteAfterCommit(removedKeys);
        }

        return MentoringQuestionResponse.from(question, fileService::resolveFileUrl);
    }

    @Override
    @Transactional
    public void deleteQuestion(Long questionId) {
        MentoringQuestion question = mentoringQuestionRepository.findById(questionId)
                .orElseThrow(() -> new MentoringQuestionNotFoundException("해당 질문을 찾을 수 없습니다."));

        List<MentoringMessage> messages =
                mentoringMessageRepository.findAllByQuestion(question);

        List<String> fileKeys = Stream.concat(
                question.getFiles().stream()
                        .map(MentoringFile::getFileUrl),
                messages.stream()
                        .flatMap(message -> message.getFiles().stream())
                        .map(MentoringFile::getFileUrl)
        ).distinct().toList();

        mentoringMessageRepository.deleteAllByQuestion(question);
        mentoringQuestionRepository.delete(question);

        fileService.deleteAfterCommit(fileKeys);
    }

    @Override
    @Transactional
    public void updateStatus(Long questionId, QuestionStatus status) {
        MentoringQuestion question = mentoringQuestionRepository.findById(questionId)
                .orElseThrow(() -> new MentoringQuestionNotFoundException("해당 질문을 찾을 수 없습니다."));
        question.setStatus(status);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MentoringQuestionResponse> getQuestionsByMentee(Long mentoringId, Long userId) {
        return mentoringQuestionRepository
                .findAllByMentoring_MentoringIdAndUser_UserId(mentoringId, userId)
                .stream()
                .map(question -> MentoringQuestionResponse.from(question, fileService::resolveFileUrl))
                .toList();
    }
}

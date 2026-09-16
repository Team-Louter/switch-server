package kr.it.louter.domain.mentoring.service.impl;

import kr.it.louter.domain.auth.entity.User;
import kr.it.louter.domain.auth.service.AuthService;
import kr.it.louter.domain.file.service.FileService;
import kr.it.louter.domain.mentoring.dto.request.CreateMessageRequest;
import kr.it.louter.domain.mentoring.dto.request.UpdateMessageRequest;
import kr.it.louter.domain.mentoring.dto.response.MentoringMessageResponse;
import kr.it.louter.domain.mentoring.entity.*;
import kr.it.louter.domain.mentoring.exception.MentoringMessageNotFoundException;
import kr.it.louter.domain.mentoring.exception.MentoringQuestionAlreadyClosedException;
import kr.it.louter.domain.mentoring.exception.MentoringQuestionNotFoundException;
import kr.it.louter.domain.mentoring.exception.NotMentoringMemberException;
import kr.it.louter.domain.mentoring.repository.MentoringMemberRepository;
import kr.it.louter.domain.mentoring.repository.MentoringMessageRepository;
import kr.it.louter.domain.mentoring.repository.MentoringQuestionRepository;
import kr.it.louter.domain.mentoring.service.MentoringMessageService;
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

@Service
@RequiredArgsConstructor
public class MentoringMessageServiceImpl implements MentoringMessageService {
    private final MentoringMessageRepository mentoringMessageRepository;
    private final MentoringQuestionRepository mentoringQuestionRepository;
    private final AuthService authService;
    private final MentoringMemberRepository mentoringMemberRepository;
    private final NotiDispatchService notiDispatchService;
    private final FileService fileService;
    private final PointService pointService;

    @Override
    @Transactional
    public MentoringMessageResponse createMessage(CreateMessageRequest request){
        User user = authService.getCurrentUser();

        MentoringQuestion question = mentoringQuestionRepository.findById(request.getQuestionId())
                .orElseThrow(() -> new MentoringQuestionNotFoundException("질문을 찾을 수 없습니다."));

        if (question.getStatus() == QuestionStatus.DONE) {
            throw new MentoringQuestionAlreadyClosedException("종료된 질문에는 메시지를 작성할 수 없습니다.");
        }

        mentoringMemberRepository.findByMentoringAndUser_UserId(question.getMentoring(), user.getUserId())
                .orElseThrow(() -> new NotMentoringMemberException("해당 멘토링 방의 멤버가 아닙니다."));

        MentoringMessage message = MentoringMessage.builder()
                .question(question)
                .user(user)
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
                        .message(message)
                        .build())
                .toList();

        message.setFiles(mentoringFiles);

        mentoringMessageRepository.save(message);

        Long authorId = user.getUserId();
        Long questionerId = question.getUser().getUserId();

        List.of(authorId, questionerId).stream()
                .distinct()
                .sorted()
                .forEach(receiverId -> pointService.grantPoint(
                        receiverId,
                        PointType.MENTORING_MESSAGE_CREATED,
                        message.getMessageId()
                ));

        Boolean writtenByQuestioner = question.getUser().getUserId().equals(user.getUserId());

        question.setStatus(writtenByQuestioner ? QuestionStatus.PAUSED : QuestionStatus.ACTIVE);

        NotificationContext notificationContext = NotificationContext.actor(
                user,
                NotificationTargetType.MENTORING_MESSAGE,
                message.getMessageId(),
                question.getQuestionId()
        );

        mentoringMemberRepository.findAllByMentoring(question.getMentoring())
                .stream()
                .map(MentoringMember::getUser)
                .filter(receiver -> !receiver.getUserId().equals(user.getUserId()))
                .forEach(receiver -> notiDispatchService.send(
                        receiver,
                        NotiType.MENTORING,
                        "새 멘토링 메시지가 등록되었습니다",
                        message.getContent(),
                        notificationContext
                ));

        return MentoringMessageResponse.from(message, fileService::resolveFileUrl);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MentoringMessageResponse> getMessages() {
        return mentoringMessageRepository.findAll().stream()
                .map(message -> MentoringMessageResponse.from(message, fileService::resolveFileUrl))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public MentoringMessageResponse getMessage(Long messageId) {
        MentoringMessage message = mentoringMessageRepository.findById(messageId)
                .orElseThrow(() -> new MentoringMessageNotFoundException("해당 멘토링 메세지를 찾을 수 없습니다."));

        return MentoringMessageResponse.from(message, fileService::resolveFileUrl);
    }

    @Override
    @Transactional
    public MentoringMessageResponse updateMessage(Long messageId, UpdateMessageRequest request) {
        MentoringMessage message = mentoringMessageRepository.findById(messageId)
                .orElseThrow(() -> new MentoringMessageNotFoundException("해당 멘토링 메세지를 찾을 수 없습니다."));

        message.setContent(request.getContent());

        if (request.getFiles() != null) {
            List<String> oldFileKeys = message.getFiles().stream()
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
                            .message(message)
                            .build())
                    .toList();

            Set<String> retainedKeys = mentoringFiles.stream()
                    .map(MentoringFile::getFileUrl)
                    .collect(Collectors.toSet());

            message.getFiles().clear();
            message.getFiles().addAll(mentoringFiles);

            List<String> removedKeys = oldFileKeys.stream()
                    .filter(key -> !retainedKeys.contains(key))
                    .toList();

            fileService.deleteAfterCommit(removedKeys);
        }

        return MentoringMessageResponse.from(message, fileService::resolveFileUrl);
    }

    @Override
    @Transactional
    public void deleteMessage(Long messageId) {
        MentoringMessage message = mentoringMessageRepository.findById(messageId)
                .orElseThrow(() ->
                        new MentoringMessageNotFoundException(
                                "해당 멘토링 메세지를 찾을 수 없습니다."
                        )
                );

        List<String> fileKeys = message.getFiles().stream()
                .map(MentoringFile::getFileUrl)
                .toList();

        mentoringMessageRepository.delete(message);

        fileService.deleteAfterCommit(fileKeys);
    }
}

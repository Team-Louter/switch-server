package kr.it.louter.domain.mentoring.service.impl;

import kr.it.louter.domain.auth.entity.User;
import kr.it.louter.domain.auth.service.AuthService;
import kr.it.louter.domain.file.service.FileService;
import kr.it.louter.domain.mentoring.dto.request.CreateMessageRequest;
import kr.it.louter.domain.mentoring.dto.request.UpdateMessageRequest;
import kr.it.louter.domain.mentoring.dto.response.MessageResponse;
import kr.it.louter.domain.mentoring.dto.response.QuestionResponse;
import kr.it.louter.domain.mentoring.entity.MentoringFile;
import kr.it.louter.domain.mentoring.entity.MentoringMessage;
import kr.it.louter.domain.mentoring.entity.MentoringQuestion;
import kr.it.louter.domain.mentoring.entity.Target;
import kr.it.louter.domain.mentoring.exception.MentoringMessageNotFoundException;
import kr.it.louter.domain.mentoring.exception.MentoringQuestionNotFoundException;
import kr.it.louter.domain.mentoring.repository.MentoringFileRepository;
import kr.it.louter.domain.mentoring.repository.MentoringMessageRepository;
import kr.it.louter.domain.mentoring.repository.MentoringQuestionRepository;
import kr.it.louter.domain.mentoring.service.MentoringMessageService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MentoringMessageServiceImpl implements MentoringMessageService {
    private final MentoringMessageRepository mentoringMessageRepository;
    private final MentoringQuestionRepository mentoringQuestionRepository;
    private final MentoringFileRepository mentoringFileRepository;
    private final FileService fileService;
    private final AuthService authService;

    // 메세지 생 및 파일 저장
    @Override
    @Transactional
    public MessageResponse createMessage(CreateMessageRequest request){
        User user = authService.getCurrentUser();

        MentoringQuestion question = mentoringQuestionRepository.findById(request.getQuestionId())
                .orElseThrow(() -> new MentoringQuestionNotFoundException("질문을 찾을 수 없습니다."));

        MentoringMessage message = MentoringMessage.builder()
                .question(question)
                .user(user)
                .content(request.getContent())
                .build();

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
                        .message(message)
                        .build())
                .toList();

        message.setFiles(mentoringFiles);
        mentoringMessageRepository.save(message);

        return MessageResponse.from(message);
    }

    // 전체 메세지 조회
    @Override
    @Transactional(readOnly = true)
    public List<MessageResponse> getMessages() {
        return mentoringMessageRepository.findAll().stream()
                .map(MessageResponse::from)
                .toList();
    }

    // 메세지 개별 조회
    @Override
    @Transactional(readOnly = true)
    public MessageResponse getMessage(Long messageId) {
        MentoringMessage message = mentoringMessageRepository.findById(messageId)
                .orElseThrow(() -> new MentoringMessageNotFoundException("해당 멘토링 메세지를 찾을 수 없습니다."));

        return MessageResponse.from(message);
    }

    // 메세지 내용 수정 (파일 수정 불가)
    @Override
    @Transactional
    public MessageResponse updateMessage(Long messageId, UpdateMessageRequest request) {
        MentoringMessage message = mentoringMessageRepository.findById(messageId)
                .orElseThrow(() -> new MentoringMessageNotFoundException("해당 멘토링 메세지를 찾을 수 없습니다."));

        message.setContent(request.getContent());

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
                        .message(message)
                        .build())
                .toList();

        return MessageResponse.from(message);
    }

    // 메세지 삭제
    @Override
    @Transactional
    public void deleteMessage(Long messageId) {
        MentoringMessage message = mentoringMessageRepository.findById(messageId)
                .orElseThrow(() -> new MentoringMessageNotFoundException("해당 멘토링 메세지를 찾을 수 없습니다."));

        mentoringMessageRepository.delete(message);
    }
}

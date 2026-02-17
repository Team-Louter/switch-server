package kr.it.louter.domain.mentoring.service.impl;

import kr.it.louter.domain.auth.entity.User;
import kr.it.louter.domain.auth.exception.UserNotFoundException;
import kr.it.louter.domain.auth.repository.UserRepository;
import kr.it.louter.domain.file.service.FileService;
import kr.it.louter.domain.mentoring.dto.request.CreateMessageRequest;
import kr.it.louter.domain.mentoring.dto.request.UpdateMessageRequest;
import kr.it.louter.domain.mentoring.dto.response.MessageResponse;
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
    private final UserRepository userRepository;
    private final MentoringFileRepository mentoringFileRepository;
    private final FileService fileService;

    @Override
    @Transactional
    public MessageResponse createMessage(CreateMessageRequest request, List<MultipartFile> files){

        MentoringQuestion question = mentoringQuestionRepository.findById(request.getQuestionId())
                .orElseThrow(() -> new MentoringQuestionNotFoundException("질문을 찾을 수 없습니다."));

        User user = userRepository.findByUserId(request.getUserId())
                .orElseThrow(() -> new UserNotFoundException("유저를 찾을 수 없습니다."));

        MentoringMessage message = MentoringMessage.builder()
                .question(question)
                .user(user)
                .content(request.getContent())
                .build();

        mentoringMessageRepository.save(message);

        List<String> fileUrls = new ArrayList<>();
        if (files != null && !files.isEmpty()) {
            for (MultipartFile file : files) {
                String storedFileName = fileService.storeFile(file);
                String fileUrl = "/api/files/download/" + storedFileName;

                MentoringFile mentoringFile = MentoringFile.builder()
                        .targetType(Target.MESSAGE)
                        .targetId(message.getMessageId())
                        .fileUrl(fileUrl)
                        .fileName(file.getOriginalFilename())
                        .fileType(file.getContentType())
                        .fileSize(file.getSize())
                        .build();

                mentoringFileRepository.save(mentoringFile);
                fileUrls.add(fileUrl);
            }
        }

        return MessageResponse.from(message, fileUrls);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MessageResponse> getMessages() {
        return mentoringMessageRepository.findAll().stream()
                .map(message -> {
                    List<String> urls = mentoringFileRepository
                            .findAllByTargetTypeAndTargetId(Target.MESSAGE, message.getMessageId())
                            .stream()
                            .map(MentoringFile::getFileUrl)
                            .toList();
                    return MessageResponse.from(message, urls);
                })
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public MessageResponse getMessage(Long messageId) {
        MentoringMessage message = mentoringMessageRepository.findById(messageId)
                .orElseThrow(() -> new MentoringMessageNotFoundException("해당 멘토링 메세지를 찾을 수 없습니다."));

        List<String> urls = mentoringFileRepository.findAllByTargetTypeAndTargetId(Target.MESSAGE, messageId)
                .stream().map(MentoringFile::getFileUrl).toList();

        return MessageResponse.from(message, urls);
    }

    @Override
    @Transactional
    public MessageResponse updateMessage(Long messageId, UpdateMessageRequest request) {
        MentoringMessage message = mentoringMessageRepository.findById(messageId)
                .orElseThrow(() -> new MentoringMessageNotFoundException("해당 멘토링 메세지를 찾을 수 없습니다."));

        message.setContent(request.getContent());

        List<String> urls = mentoringFileRepository
                .findAllByTargetTypeAndTargetId(Target.MESSAGE, messageId)
                .stream()
                .map(MentoringFile::getFileUrl)
                .toList();

        return MessageResponse.from(message, urls);
    }

    @Override
    @Transactional
    public void deleteMessage(Long messageId) {
        MentoringMessage message = mentoringMessageRepository.findById(messageId)
                .orElseThrow(() -> new MentoringMessageNotFoundException("해당 멘토링 메세지를 찾을 수 없습니다."));

        mentoringFileRepository.deleteAllByTargetTypeAndTargetId(Target.MESSAGE, messageId);
        mentoringMessageRepository.delete(message);
    }
}

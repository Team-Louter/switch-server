package kr.it.louter.domain.mentoring.service.impl;

import kr.it.louter.domain.mentoring.dto.request.CreateMessageRequest;
import kr.it.louter.domain.mentoring.dto.request.UpdateMessageRequest;
import kr.it.louter.domain.mentoring.dto.response.MessageResponse;
import kr.it.louter.domain.mentoring.entity.MentoringMessage;
import kr.it.louter.domain.mentoring.exception.MentoringMessageNotFoundException;
import kr.it.louter.domain.mentoring.repository.MentoringMessageRepository;
import kr.it.louter.domain.mentoring.service.MentoringMessageService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MentoringMessageServiceImpl implements MentoringMessageService {
    private final MentoringMessageRepository mentoringMessageRepository;

    @Override
    @Transactional
    public MessageResponse createMessage(CreateMessageRequest request){
        MentoringMessage message = MentoringMessage.builder()
                .content(request.getContent())
                .build();
        mentoringMessageRepository.save(message);
        return MessageResponse.from(message);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MessageResponse> getMessages() {
        return mentoringMessageRepository.findAll().stream()
                .map(MessageResponse::from)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public MessageResponse getMessage(Long messageId) {
        MentoringMessage message = mentoringMessageRepository.findById(messageId)
                .orElseThrow(() -> new MentoringMessageNotFoundException("해당 멘토링 메세지를 찾을 수 없습니다."));

        return MessageResponse.from(message);
    }

    @Override
    @Transactional
    public MessageResponse updateMessage(Long messageId, UpdateMessageRequest request) {
        MentoringMessage message = mentoringMessageRepository.findById(messageId)
                .orElseThrow(() -> new MentoringMessageNotFoundException("해당 멘토링 메세지를 찾을 수 없습니다."));

        message.setContent(request.getContent());

        return MessageResponse.from(message);
    }

    @Override
    @Transactional
    public void deleteMessage(Long messageId) {
        MentoringMessage message = mentoringMessageRepository.findById(messageId)
                .orElseThrow(() -> new MentoringMessageNotFoundException("해당 멘토링 메세지를 찾을 수 없습니다."));

        mentoringMessageRepository.delete(message);
    }
}

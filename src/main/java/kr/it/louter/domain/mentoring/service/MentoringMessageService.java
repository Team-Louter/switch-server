package kr.it.louter.domain.mentoring.service;

import kr.it.louter.domain.mentoring.dto.request.CreateMessageRequest;
import kr.it.louter.domain.mentoring.dto.request.UpdateMessageRequest;
import kr.it.louter.domain.mentoring.dto.response.MessageResponse;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface MentoringMessageService {

    MessageResponse createMessage(CreateMessageRequest request, List<MultipartFile> files);

    List<MessageResponse> getMessages();

    MessageResponse getMessage(Long messageId);

    MessageResponse updateMessage(Long messageId, UpdateMessageRequest request);

    void deleteMessage(Long messageId);
}

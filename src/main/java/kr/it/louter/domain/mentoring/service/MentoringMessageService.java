package kr.it.louter.domain.mentoring.service;

import kr.it.louter.domain.mentoring.dto.request.CreateMessageRequest;
import kr.it.louter.domain.mentoring.dto.request.UpdateMessageRequest;
import kr.it.louter.domain.mentoring.dto.response.MentoringMessageResponse;

import java.util.List;

public interface MentoringMessageService {

    MentoringMessageResponse createMessage(CreateMessageRequest request);

    List<MentoringMessageResponse> getMessages();

    MentoringMessageResponse getMessage(Long messageId);

    MentoringMessageResponse updateMessage(Long messageId, UpdateMessageRequest request);

    void deleteMessage(Long messageId);
}

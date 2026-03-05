package kr.it.louter.domain.mentoring.dto.response;

import kr.it.louter.domain.mentoring.dto.request.MentoringFileRequest;
import kr.it.louter.domain.mentoring.entity.MentoringMessage;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Builder
public class MessageResponse {
    private Long messageId;
    private Long questionId;
    private Long userId;
    private String content;
    private List<MentoringFileResponse> files;
    private LocalDateTime createdAt;

    public static MessageResponse from(MentoringMessage message) {
        List<MentoringFileResponse> files = message.getFiles()
                .stream()
                .map(MentoringFileResponse::from)
                .toList();

        return MessageResponse.builder()
                .messageId(message.getMessageId())
                .questionId(message.getQuestion().getQuestionId())
                .userId(message.getUser().getUserId())
                .content(message.getContent())
                .files(files)
                .createdAt(message.getCreatedAt())
                .build();
    }
}

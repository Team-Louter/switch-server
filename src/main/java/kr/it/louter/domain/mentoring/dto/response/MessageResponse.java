package kr.it.louter.domain.mentoring.dto.response;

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
    private List<String> fileUrls;
    private LocalDateTime createdAt;

    public static MessageResponse from(MentoringMessage message, List<String> fileUrls) {
        return MessageResponse.builder()
                .messageId(message.getMessageId())
                .questionId(message.getQuestion().getQuestionId())
                .userId(message.getUser().getUserId())
                .content(message.getContent())
                .fileUrls(fileUrls)
                .createdAt(message.getCreatedAt())
                .build();
    }
}

package kr.it.louter.domain.mentoring.dto.response;

import kr.it.louter.domain.mentoring.entity.MentoringMessage;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.List;
import java.util.function.Function;

@Getter
@Builder
public class MentoringMessageResponse {
    private Long messageId;
    private Long questionId;
    private Long userId;
    private String userName;
    private String profileImageUrl;
    private String content;
    private List<MentoringFileResponse> files;
    private LocalDateTime createdAt;

    public static MentoringMessageResponse from(MentoringMessage message) {
        return from(message, Function.identity());
    }

    public static MentoringMessageResponse from(MentoringMessage message, Function<String, String> fileUrlResolver) {
        List<MentoringFileResponse> files = message.getFiles().stream()
                .map(file -> MentoringFileResponse.from(file, fileUrlResolver))
                .toList();

        return MentoringMessageResponse.builder()
                .messageId(message.getMessageId())
                .questionId(message.getQuestion().getQuestionId())
                .userId(message.getUser().getUserId())
                .userName(message.getUser().getUserName())
                .profileImageUrl(fileUrlResolver.apply(message.getUser().getProfileImageUrl()))
                .content(message.getContent())
                .files(files)
                .createdAt(message.getCreatedAt())
                .build();
    }
}

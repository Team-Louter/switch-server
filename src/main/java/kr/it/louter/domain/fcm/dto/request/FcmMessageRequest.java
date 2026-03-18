package kr.it.louter.domain.fcm.dto.request;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class FcmMessageRequest {
    private String fcmToken;
    private String title;
    private String body;
}

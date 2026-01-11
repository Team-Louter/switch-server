package kr.it.louter.domain.auth.dto.response;

import jakarta.validation.constraints.NotBlank;
import kr.it.louter.domain.auth.entity.User;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class SendVerificationEmailResponse {
    @NotBlank
    private String userEmail;

    public static SendVerificationEmailResponse from(User user) {
        return SendVerificationEmailResponse.builder()
                .userEmail(user.getUserEmail())
                .build();
    }
}

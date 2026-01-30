package kr.it.louter.domain.profile.dto.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateProfileRequest {
    private String profileImageUrl;
    private String userName;
    private Integer hakbun;
}

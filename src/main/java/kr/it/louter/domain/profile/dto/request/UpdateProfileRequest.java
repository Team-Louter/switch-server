package kr.it.louter.domain.profile.dto.request;

import kr.it.louter.domain.auth.entity.Major;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class UpdateProfileRequest {
    private String profileImageUrl;
    private String userName;
    private Integer hakbun;

    private List<Major> majors;
    private String githubUrl;
    private String linkedinUrl;
}

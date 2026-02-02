package kr.it.louter.domain.main.dto.response;

import kr.it.louter.domain.auth.entity.Major;
import kr.it.louter.domain.auth.entity.Role;
import kr.it.louter.domain.auth.entity.User;
import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
public class MainMemberResponse {
    private Long userId;
    private String userName;
    private String profileImageUrl;
    private List<Major> majors;
    private Role role;
    private Integer generation;
    private String githubUrl;
    private String linkedinUrl;

    public static MainMemberResponse from(User user) {
        return MainMemberResponse.builder()
                .userId(user.getUserId())
                .userName(user.getUserName())
                .profileImageUrl(user.getProfileImageUrl())
                .majors(user.getMajors())
                .role(user.getRole())
                .generation(user.getGeneration())
                .githubUrl(user.getGithubUrl())
                .linkedinUrl(user.getLinkedinUrl())
                .build();
    }
}

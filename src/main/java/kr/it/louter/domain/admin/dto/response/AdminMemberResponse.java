package kr.it.louter.domain.admin.dto.response;

import kr.it.louter.domain.auth.entity.Role;
import kr.it.louter.domain.auth.entity.User;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class AdminMemberResponse {
    private Long userId;
    private String userName;
    private Integer grade;
    private Integer classRoom;
    private Integer number;
    private Role role;
    private String userEmail;

    public static AdminMemberResponse from(User user) {
        return AdminMemberResponse.builder()
                .userId(user.getUserId())
                .userName(user.getUserName())
                .grade(user.getGrade())
                .classRoom(user.getClassRoom())
                .number(user.getNumber())
                .role(user.getRole())
                .userEmail(user.getUserEmail())
                .build();
    }
}

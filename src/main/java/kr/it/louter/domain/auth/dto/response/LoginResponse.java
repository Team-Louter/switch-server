package kr.it.louter.domain.auth.dto.response;

import kr.it.louter.domain.auth.entity.Provider;
import kr.it.louter.domain.auth.entity.User;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class LoginResponse {
    private String token;
    private Integer studentId;
    private Integer generation;
    private Integer grade;
    private Integer classRoom;
    private Integer number;
    private String userName;
    private Long userId;
    private String userEmail;
    private Provider userProvider;

    public static LoginResponse from(User user, String jwtToken) {
        return LoginResponse.builder()
                .token(jwtToken)
                .studentId(user.getStudentId())
                .generation(user.getGeneration())
                .grade(user.getGrade())
                .classRoom(user.getClassRoom())
                .number(user.getNumber())
                .userName(user.getUserName())
                .userId(user.getUserId())
                .userEmail(user.getUserEmail())
                .userProvider(user.getUserProvider())
                .build();
    }
}

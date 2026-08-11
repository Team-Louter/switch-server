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
    private boolean requiresExtraSignup;

    public static LoginResponse from(User user, String jwtToken) {
        Integer studentId = user.getStudentId();

        return LoginResponse.builder()
                .token(jwtToken)
                .studentId(studentId)
                .generation(user.getGeneration())
                .grade(studentId == null ? null : studentId / 1000)
                .classRoom(studentId == null ? null : (studentId % 1000) / 100)
                .number(studentId == null ? null : studentId % 100)
                .userName(user.getUserName())
                .userId(user.getUserId())
                .userEmail(user.getUserEmail())
                .userProvider(user.getUserProvider())
                .requiresExtraSignup(
                        user.getUserProvider() == Provider.GOOGLE
                                && !user.isRegistered()
                )
                .build();
    }
}

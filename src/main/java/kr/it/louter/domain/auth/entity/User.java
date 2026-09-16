package kr.it.louter.domain.auth.entity;

import jakarta.persistence.*;
import kr.it.louter.domain.schedule.entity.ScheduleUser;
import kr.it.louter.global.common.BaseEntity;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
@Table(name = "users")
public class User extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id")
    private Long userId;

    @Column(name = "user_name", nullable = true, length = 50)
    private String userName;

    @Column(name = "user_email", nullable = false, length = 50, unique = true)
    private String userEmail;

    @Column(name = "user_password", nullable = true, length = 255)
    private String userPassword;

    @Enumerated(EnumType.STRING)
    @Column(name = "provider")
    @Builder.Default
    private Provider userProvider = Provider.SELF;

    @Column(name = "student_id", nullable = true)
    private Integer studentId;

    @Column(name = "generation", nullable = true)
    private Integer generation;

    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false)
    @Builder.Default
    private Role role = Role.MENTEE;

    @Column(name = "profile_image_url")
    private String profileImageUrl;

    @Column(name = "is_registered", nullable = false)
    private boolean isRegistered = false;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<ScheduleUser> scheduleUsers = new ArrayList<>();

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(
            name = "user_majors",
            joinColumns = @JoinColumn(name = "user_id")
    )
    @Enumerated(EnumType.STRING)
    @Builder.Default
    @Column(name = "major")
    private List<Major> majors = new ArrayList<>();

    @Column(name = "github_url")
    private String githubUrl;

    @Column(name = "linkedin_url")
    private String linkedinUrl;

    @Column(name = "fcm_token")
    private String fcmToken;

    @Column(name = "discord_user_id", length = 50, unique = true)
    private String discordUserId;

    @Column(name = "recovery_email", length = 254, unique = true)
    private String recoveryEmail;

    @Column(name = "last_login_at")
    private LocalDateTime lastLoginAt;

    @Column(name = "user_point", nullable = false)
    @Builder.Default
    private Integer userPoint = 0;

    @Column(name = "signup_point_granted", nullable = false)
    @Builder.Default
    private boolean signupPointGranted = false;

    @Column(name = "github_point_granted", nullable = false)
    @Builder.Default
    private boolean githubPointGranted = false;

    @Column(name = "linkedin_point_granted", nullable = false)
    @Builder.Default
    private boolean linkedinPointGranted = false;

    @Column(name = "google_subject", length = 255, unique = true)
    private String googleSubject;

    @Column(name = "recovery_google_subject", length = 255, unique = true)
    private String recoveryGoogleSubject;

    public void earnPoints(int amount) {
        validatePositivePointAmount(amount);
        this.userPoint = Math.addExact(currentPoint(), amount);
    }

    public boolean spendPoints(int amount) {
        validatePositivePointAmount(amount);

        int currentPoint = currentPoint();
        if (currentPoint < amount) {
            return false;
        }

        this.userPoint = currentPoint - amount;
        return true;
    }

    private int currentPoint() {
        return userPoint == null ? 0 : userPoint;
    }

    private void validatePositivePointAmount(int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("포인트는 0보다 커야 합니다.");
        }
    }

    // 유도 속성. 학번으로 학년, 반, 번호 추출
    @Transient
    public int getGrade() {
        return studentId / 1000;
    }

    @Transient
    public int getClassRoom() {
        return (studentId % 1000) / 100;
    }

    @Transient
    public int getNumber() {
        return studentId % 100;
    }
}

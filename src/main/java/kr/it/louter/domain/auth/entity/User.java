package kr.it.louter.domain.auth.entity;

import jakarta.persistence.*;
import kr.it.louter.domain.schedule.entity.ScheduleUser;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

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
public class User {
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

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "student_id", nullable = true)
    private Integer studentId;

    @Column(name = "generation", nullable = true)
    private Integer generation;

    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false)
    @Builder.Default
    private Role role = Role.MENTEE;

    @Column(name = "nickname1", length = 50)
    private String nickname1;

    @Column(name = "nickname2", length = 50)
    private String nickname2;

    @Column(name = "nickname3", length = 50)
    private String nickname3;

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

    public List<String> getNicknames() {
        return List.of(nickname1, nickname2, nickname3)
                .stream()
                .filter(n -> n != null && !n.isBlank())
                .toList();
    }
}

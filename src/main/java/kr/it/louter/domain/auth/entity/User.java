package kr.it.louter.domain.auth.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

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
    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "user_name", nullable = false, length = 50)
    private String userName;

    @Column(name = "user_email", nullable = false, length = 50)
    private String userEmail;

    @Column(name = "user_password", nullable = false, length = 50)
    private String userPassword;

    @Enumerated(EnumType.STRING)
    @Column(name = "provider")
    @Builder.Default
    private Provider userProvider = Provider.SELF;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "hakbun", nullable = false, length = 10)
    private Integer hakbun;

    @Enumerated(EnumType.STRING)
    @Column(name = "role")
    @Builder.Default
    private Role userRole = Role.MEMBER;

    @Column(name = "nickname1", length = 50)
    private String nickname1;

    @Column(name = "nickname2", length = 50)
    private String nickname2;

    @Column(name = "nickname3", length = 50)
    private String nickname3;
}

package kr.it.louter.domain.mentoring.entity;

import jakarta.persistence.*;
import kr.it.louter.domain.auth.entity.Role;
import kr.it.louter.domain.auth.entity.User;
import lombok.*;

import java.util.List;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Builder
@Table(name = "mentoring_member")
public class MentoringMember {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "member_id")
    private Long memberId;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinColumn(name = "mentoring_id")
    private List<Mentoring> mentoring;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "mentee_id")
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(name = "role")
    private Role role;



}

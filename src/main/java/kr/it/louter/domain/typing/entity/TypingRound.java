package kr.it.louter.domain.typing.entity;

import jakarta.persistence.*;
import kr.it.louter.domain.auth.entity.User;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Builder
@Table(name = "typing_round")
public class TypingRound {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "round_id")
    private Long roundId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @OneToMany(fetch = FetchType.LAZY)
    @JoinColumn(name = "problems")
    private List<TypingProblem> problems = new ArrayList<>();

    @OneToOne(fetch = FetchType.LAZY)
    private TypingResult result;
}

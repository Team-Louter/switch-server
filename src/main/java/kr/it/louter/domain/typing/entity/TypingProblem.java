package kr.it.louter.domain.typing.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Builder
@Table(name = "typings")
public class TypingProblem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "problem_id")
    private Long problemId;

    @Column(name = "problem_type", nullable = false)
    @Builder.Default
    private ProblemType problemType = ProblemType.DAILY;

    @Column(name = "problem_language", nullable = false)
    @Builder.Default
    private ProblemLanguage problemLanguage = ProblemLanguage.JAVA;

    @Column(name = "content", nullable = false)
    private String content;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime cratedAt;

    private LocalDateTime updatedAt;
}

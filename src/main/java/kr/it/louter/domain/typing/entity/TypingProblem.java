package kr.it.louter.domain.typing.entity;

import jakarta.persistence.*;
import kr.it.louter.global.common.BaseEntity;
import lombok.*;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Builder
@Table(name = "typings")
public class TypingProblem extends BaseEntity {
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
}

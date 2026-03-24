package kr.it.louter.domain.mentoring.entity;

import jakarta.persistence.*;
import kr.it.louter.global.common.BaseEntity;
import lombok.*;

@Entity
@AllArgsConstructor
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
@Setter
@Builder
@Table(name = "mentoring")
public class Mentoring extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "mentoring_id")
    private Long mentoringId;

    @Column(name = "mentoring_name", nullable = false, length = 50)
    private String mentoringName;
}

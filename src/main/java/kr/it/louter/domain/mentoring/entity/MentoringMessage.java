package kr.it.louter.domain.mentoring.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Builder
@Table(name = "mentoring_messages")
public class MentoringMessage {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)

}

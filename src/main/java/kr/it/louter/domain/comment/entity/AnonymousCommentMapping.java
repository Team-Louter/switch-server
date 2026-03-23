package kr.it.louter.domain.comment.entity;

import jakarta.persistence.*;
import kr.it.louter.domain.auth.entity.User;
import kr.it.louter.domain.post.entity.Post;
import lombok.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "comment_anonymous_mapping",
        uniqueConstraints = @UniqueConstraint(columnNames = {"post_id", "user_id"}))public class AnonymousCommentMapping {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "post_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Post post;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private User user;

    @Column(name = "anonymous_nickname", nullable = false, length = 50)
    private String anonymousNickname;
}

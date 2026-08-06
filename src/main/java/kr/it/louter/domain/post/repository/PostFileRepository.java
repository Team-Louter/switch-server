package kr.it.louter.domain.post.repository;

import kr.it.louter.domain.post.entity.PostFile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;

@Repository
public interface PostFileRepository extends JpaRepository<PostFile, Long> {
    @Query("""
        select pf from PostFile pf
        where pf.post.postId in :postIds
        order by pf.post.postId asc, pf.fileId asc
    """)
    List<PostFile> findAllByPostIds(@Param("postIds") Collection<Long> postIds);

    @Query("""
        select pf.fileUrl from PostFile pf
        where pf.post.user.userId in :userIds
    """)
    List<String> findFileUrlsByUserIds(@Param("userIds") Collection<Long> userIds);
}

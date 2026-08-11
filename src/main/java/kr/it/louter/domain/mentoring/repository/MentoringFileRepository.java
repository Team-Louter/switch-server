package kr.it.louter.domain.mentoring.repository;

import kr.it.louter.domain.mentoring.entity.MentoringFile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;

@Repository
public interface MentoringFileRepository extends JpaRepository<MentoringFile, Long> {

    @Query("""
        select mf.fileUrl
        from MentoringFile mf
        left join mf.question q
        left join mf.message m
        left join m.question mq
        left join q.user qu
        left join m.user mu
        left join mq.user mqu
        where qu.userId in :userIds
           or mu.userId in :userIds
           or mqu.userId in :userIds
    """)
    List<String> findFileUrlsByUserIds(@Param("userIds") Collection<Long> userIds);

    @Query("""
        select mf.fileUrl
        from MentoringFile mf
        left join mf.question q
        left join mf.message m
        left join m.question mq
        left join q.mentoring qm
        left join mq.mentoring mqm
        where qm.mentoringId = :mentoringId
           or mqm.mentoringId = :mentoringId
    """)
    List<String> findFileUrlsByMentoringId(@Param("mentoringId") Long mentoringId);
}

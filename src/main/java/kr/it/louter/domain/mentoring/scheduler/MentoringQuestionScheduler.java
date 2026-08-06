package kr.it.louter.domain.mentoring.scheduler;

import kr.it.louter.domain.auth.entity.Role;
import kr.it.louter.domain.mentoring.entity.MentoringMessage;
import kr.it.louter.domain.mentoring.entity.QuestionStatus;
import kr.it.louter.domain.mentoring.repository.MentoringMessageRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class MentoringQuestionScheduler {
    private final MentoringMessageRepository mentoringMessageRepository;

    @Scheduled(cron = "0 0 * * * *", zone = "Asia/Seoul")
    @Transactional
    public void closeInactiveQuestions() {
        LocalDateTime threshold = LocalDateTime.now().minusDays(3);
        List<MentoringMessage> candidates = mentoringMessageRepository.findAutoCloseCandidates(
                QuestionStatus.ACTIVE,
                Role.MENTOR,
                threshold
        );
        candidates.forEach(message -> message.getQuestion().setStatus(QuestionStatus.DONE));
        log.info("멘토링 질문 자동 종료: {}건", candidates.size());
    }
}

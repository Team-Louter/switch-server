package kr.it.louter.domain.mentoring.scheduler;

import kr.it.louter.domain.mentoring.entity.MentoringMessage;
import kr.it.louter.domain.mentoring.entity.QuestionStatus;
import kr.it.louter.domain.mentoring.repository.MentoringMessageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class MentoringQuestionScheduler {
    private final MentoringMessageRepository messageRepository;

    @Scheduled(cron = "0 0 * * * *", zone = "Asia/Seoul")
    @Transactional
    public void autoCloseQuestions() {
        LocalDateTime autoCloseStandard = LocalDateTime.now().minusDays(3);

        List<MentoringMessage> candidates = messageRepository
                .findAutoClosedCandidates(QuestionStatus.ACTIVE, autoCloseStandard);

        candidates.stream()
                .map(MentoringMessage::getQuestion)
                .distinct()
                .forEach(question -> question.setStatus(QuestionStatus.DONE));
    }
}

package kr.it.louter.domain.study.service;

import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Optional;

public interface StudyReminderTargetService {
    Optional<StudyReminderTargets> findTargets(LocalDate date);
}

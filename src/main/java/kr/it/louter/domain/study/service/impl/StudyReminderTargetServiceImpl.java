package kr.it.louter.domain.study.service.impl;

import kr.it.louter.domain.auth.entity.Role;
import kr.it.louter.domain.auth.entity.User;
import kr.it.louter.domain.auth.repository.UserRepository;
import kr.it.louter.domain.study.entity.Study;
import kr.it.louter.domain.study.repository.StudyRepository;
import kr.it.louter.domain.study.service.StudyReminderTargetService;
import kr.it.louter.domain.study.service.StudyReminderTargets;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.TemporalAdjusters;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StudyReminderTargetServiceImpl implements StudyReminderTargetService {
    private static final Comparator<User> USER_ORDER = Comparator
            .comparing(
                    User::getStudentId,
                    Comparator.nullsLast(Integer::compareTo)
            )
            .thenComparing(
                    User::getUserId,
                    Comparator.nullsLast(Long::compareTo)
            );
    private final StudyRepository studyRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public Optional<StudyReminderTargets> findTargets(LocalDate date) {
        StudyPeriod period = findStudyPeriod(date);

        if (period == null) {
            return Optional.empty();
        }

        Set<Long> submittedUserIds = studyRepository
                .findAllByYearAndMonthAndWeekNumber(
                        period.year(),
                        period.month(),
                        period.weekNumber()
                )
                .stream()
                .map(Study::getUser)
                .map(User::getUserId)
                .collect(Collectors.toSet());

        List<User> unsubmittedUsers = userRepository
                .findAllByRole(Role.MENTEE)
                .stream()
                .filter(user -> !submittedUserIds.contains(user.getUserId()))
                .sorted(USER_ORDER)
                .toList();

        return Optional.of(new StudyReminderTargets(
                period.year(),
                period.month(),
                period.weekNumber(),
                unsubmittedUsers
        ));
    }

    private StudyPeriod findStudyPeriod(LocalDate date) {
        int year = date.getYear();
        int month = date.getMonthValue();

        for (int weekNumber = 1; weekNumber <= 6; weekNumber++) {
            LocalDate deadlineDate = getDeadlineDate(year, month, weekNumber);

            if (deadlineDate.equals(date)) {
                return new StudyPeriod(year, month, weekNumber);
            }
        }

        return null;
    }

    private LocalDate getDeadlineDate(
            int year,
            int month,
            int weekNumber
    ) {
        YearMonth yearMonth = YearMonth.of(year, month);
        LocalDate firstDayOfMonth = yearMonth.atDay(1);

        LocalDate calendarStart = firstDayOfMonth.with(
                TemporalAdjusters.previousOrSame(DayOfWeek.SATURDAY)
        );

        LocalDate weekStart = calendarStart.plusWeeks(weekNumber - 1L);

        return weekStart.plusDays(6);
    }

    private record StudyPeriod(
            int year,
            int month,
            int weekNumber
    ) {
    }
}

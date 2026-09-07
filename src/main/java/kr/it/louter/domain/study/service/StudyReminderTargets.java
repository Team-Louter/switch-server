package kr.it.louter.domain.study.service;


import kr.it.louter.domain.auth.entity.User;

import java.util.List;

public record StudyReminderTargets(
        int year,
        int month,
        int weekNumber,
        List<User> unsubmittedUsers
) {
    public StudyReminderTargets {
        unsubmittedUsers = List.copyOf(unsubmittedUsers);
    }
}

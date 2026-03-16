package kr.it.louter.domain.fcm.service;

import kr.it.louter.domain.schedule.dto.request.ScheduleEmailRequest;

import java.util.List;

public interface FirebaseService {
    void sendScheduleReminder(ScheduleEmailRequest request, String fcmToken);

    void sendBatch(List<ScheduleEmailRequest> requests, List<String> fcmTokens);
}

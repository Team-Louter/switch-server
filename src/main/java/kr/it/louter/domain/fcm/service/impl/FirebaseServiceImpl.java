package kr.it.louter.domain.fcm.service.impl;

import com.google.firebase.messaging.*;
import kr.it.louter.domain.fcm.service.FirebaseService;
import kr.it.louter.domain.schedule.dto.request.ScheduleEmailRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.IntStream;

@Service
@RequiredArgsConstructor
@Slf4j
@ConditionalOnProperty(name = "firebase.enabled", matchIfMissing = true)
public class FirebaseServiceImpl implements FirebaseService {
    private final FirebaseMessaging firebaseMessaging;

    @Override
    public void sendScheduleReminder(ScheduleEmailRequest request, String fcmToken) {
        try {
            Message message = Message.builder()
                    .setToken(fcmToken)
                    .setNotification(
                            Notification.builder()
                                    .setTitle("[일정 알림] " + request.getScheduleTitle())
                                    .setBody(buildBody(request))
                                    .build()
                    )
                    .setWebpushConfig(
                            WebpushConfig.builder()
                                    .setNotification(
                                            WebpushNotification.builder()
                                                    .setIcon("/icons/notification-icon.png")
                                                    .build()
                                    )
                                    .setFcmOptions(
                                            WebpushFcmOptions.builder()
                                                    .setLink("/schedule")
                                                    .build()
                                    )
                                    .build()
                    )
                    .build();
            String response = firebaseMessaging.send(message);
            log.info("FCM 발송 완료 - messageId: {}, 수신자: {}", response, request.getUserName());
        } catch (FirebaseMessagingException e) {
            log.error("FCM 발송 실패 - 수신자: {}, 오류: {}", request.getUserEmail(), e.getMessage());
        }
    }

        @Override
        public void sendBatch(List<ScheduleEmailRequest> requests, List<String> fcmTokens) {
            List<Message> messages = IntStream.range(0, requests.size())
                    .mapToObj(i -> Message.builder()
                            .setToken(fcmTokens.get(i))
                            .setNotification(
                                    Notification.builder()
                                            .setTitle("[일정 알림] " + requests.get(i).getScheduleTitle())
                                            .setBody(buildBody(requests.get(i)))
                                            .build()
                            )
                            .build()
                    )
                    .toList();

            try {
                BatchResponse response = firebaseMessaging.sendEach(messages);
                log.info("배치 FCM 발송 완료 - 성공: {}, 실패: {}",
                        response.getSuccessCount(), response.getFailureCount());
            } catch (FirebaseMessagingException e) {
                log.error("배치 FCM 발송 실패: {}", e.getMessage());
            }
        }

    private String buildBody(ScheduleEmailRequest request) {
        return String.format("내일(%s) 예정된 일정: %s",
                request.getScheduleDate().format(DateTimeFormatter.ofPattern("MM월 dd일")),
                request.getScheduleTitle()
        );
    }
}

package kr.it.louter.domain.notification.service.impl;

import kr.it.louter.domain.auth.entity.User;
import kr.it.louter.domain.fcm.dto.request.FcmMessageRequest;
import kr.it.louter.domain.fcm.service.FirebaseService;
import kr.it.louter.domain.notification.service.PushNotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class PushNotificationServiceImpl implements PushNotificationService {
    private final ObjectProvider<FirebaseService> firebaseServiceProvider;
    private static final int MAX_BODY_LENGTH = 300;

    @Override
    public void send(User receiver, String title, String body) {
        if (receiver == null) {
            log.debug("푸시 발송 생략 - 수신자 없음");
            return;
        }

        String fcmToken = receiver.getFcmToken();
        if (fcmToken == null || fcmToken.isBlank()) {
            log.debug("푸시 발송 생략 - FCM 토큰 없음, userName={}", receiver.getUserName());
            return;
        }

        FirebaseService firebaseService = firebaseServiceProvider.getIfAvailable();
        if (firebaseService == null) {
            log.debug("푸시 발송 생략 - FirebaseService Bean 없음");
            return;
        }

        FcmMessageRequest request = FcmMessageRequest.builder()
                .fcmToken(fcmToken)
                .title(title)
                .body(createPushBody(body))
                .build();

        firebaseService.sendBatch(List.of(request));
    }

    private String createPushBody(String body) {
        if (body == null || body.isBlank()) {
            return "새 알림을 확인해보세요.";
        }

        if (body.length() <= MAX_BODY_LENGTH) {
            return body;
        }

        return body.substring(0, MAX_BODY_LENGTH - 3) + "...";
    }
}

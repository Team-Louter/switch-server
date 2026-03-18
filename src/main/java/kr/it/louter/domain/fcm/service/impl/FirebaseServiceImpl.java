package kr.it.louter.domain.fcm.service.impl;

import com.google.firebase.messaging.*;
import kr.it.louter.domain.fcm.dto.request.FcmMessageRequest;
import kr.it.louter.domain.fcm.service.FirebaseService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@ConditionalOnProperty(name = "firebase.enabled", matchIfMissing = true)
public class FirebaseServiceImpl implements FirebaseService {
    private final FirebaseMessaging firebaseMessaging;
        @Override
        public void sendBatch(List<FcmMessageRequest> requests) {
            List<Message> messages = requests.stream()
                    .map(req -> Message.builder()
                            .setToken(req.getFcmToken())
                            .setNotification(
                                    Notification.builder()
                                            .setTitle(req.getTitle())
                                            .setBody(req.getBody())
                                            .build()
                            )
                            .build())
                    .toList();

            try {
                BatchResponse response = firebaseMessaging.sendEach(messages);
                log.info("배치 FCM 발송 완료 - 성공: {}, 실패: {}",
                        response.getSuccessCount(), response.getFailureCount());
            } catch (FirebaseMessagingException e) {
                log.error("배치 FCM 발송 실패: {}", e.getMessage());
            }
        }
}

package kr.it.louter.domain.fcm.controller;

import kr.it.louter.domain.auth.entity.User;
import kr.it.louter.domain.auth.repository.UserRepository;
import kr.it.louter.domain.auth.service.AuthService;
import kr.it.louter.domain.fcm.dto.request.SaveFcmTokenRequest;
import kr.it.louter.domain.fcm.service.FirebaseService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;

@RestController
@RequiredArgsConstructor
@Slf4j
@RequestMapping("/fcm")
@ConditionalOnProperty(name = "firebase.enabled", matchIfMissing = true)
public class FcmController {
    private UserRepository userRepository;
    private FirebaseService firebaseService;
    private AuthService authService;

    @PostMapping("/token")
    public void saveFcmToken(@RequestBody SaveFcmTokenRequest request) {
        try {
            User user = authService.getCurrentUser();
            user.setFcmToken(request.getToken());
            userRepository.save(user);
        } catch (Exception e) {
            log.error("FCM 토큰 저장 실패: {}", e.getMessage(), e);
            throw e;
        }

    }
}

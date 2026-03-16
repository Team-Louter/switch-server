package kr.it.louter.domain.fcm.controller;

import kr.it.louter.domain.auth.entity.User;
import kr.it.louter.domain.auth.repository.UserRepository;
import kr.it.louter.domain.auth.service.AuthService;
import kr.it.louter.domain.fcm.dto.request.SaveFcmTokenRequest;
import kr.it.louter.domain.fcm.service.FirebaseService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;

@RestController
@RequiredArgsConstructor
@RequestMapping("/fcm")
@ConditionalOnProperty(name = "firebase.enabled", matchIfMissing = true)
public class FcmController {
    private UserRepository userRepository;
    private FirebaseService firebaseService;
    private AuthService authService;

    @PostMapping("/token")
    public void saveFcmToken(@RequestBody SaveFcmTokenRequest request) {
        User user = authService.getCurrentUser();
        user.setFcmToken(request.getToken());
        userRepository.save(user);
    }
}

package kr.it.louter.domain.notification.controller;

import jakarta.validation.Valid;
import kr.it.louter.domain.notification.dto.request.UpdateNotiSetRequest;
import kr.it.louter.domain.notification.dto.request.UpdateNotiTypeRequest;
import kr.it.louter.domain.notification.dto.response.NotiSetResponse;
import kr.it.louter.domain.notification.service.NotiSetService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/notification/settings")
public class NotiSetController {
    private final NotiSetService notiSetService;

    @GetMapping
    public NotiSetResponse getSettings() {
        return notiSetService.getSettings();
    }

    @PutMapping
    public NotiSetResponse updateNotificationSettings(@RequestBody @Valid UpdateNotiSetRequest request) {
        return notiSetService.updateNotificationSettings(request);
    }

    @PutMapping("/type")
    public NotiSetResponse updateNotificationTypeSettings(@RequestBody @Valid UpdateNotiTypeRequest request) {
        return notiSetService.updateNotificationTypeSettings(request);
    }
}

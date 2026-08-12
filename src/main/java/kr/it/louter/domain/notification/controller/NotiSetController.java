package kr.it.louter.domain.notification.controller;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import kr.it.louter.domain.notification.dto.request.PatchNotiSetRequest;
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

    @PatchMapping
    @Operation(summary = "알림 설정 단건 변경")
    public NotiSetResponse updateSingleSetting(
            @RequestBody @Valid PatchNotiSetRequest request
    ) {
        return notiSetService.updateSingleSetting(request);
    }
}

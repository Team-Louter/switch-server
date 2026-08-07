package kr.it.louter.domain.profile.controller;

import kr.it.louter.domain.profile.dto.response.CustomizePageResponse;
import kr.it.louter.domain.profile.service.CustomizationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class CustomizationController {

    private final CustomizationService customizationService;

    @GetMapping("/profile/customize")
    public CustomizePageResponse customizeProfile() {
        return customizationService.getCustomizePage();
    }
}

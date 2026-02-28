package kr.it.louter.domain.mentoring.controller;

import jakarta.validation.Valid;
import kr.it.louter.domain.auth.data.CustomOAuth2User;
import kr.it.louter.domain.mentoring.dto.request.CreateMentoringRequest;
import kr.it.louter.domain.mentoring.dto.response.MentoringResponse;
import kr.it.louter.domain.mentoring.service.MentoringService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/mentoring")
public class MentoringController {

    private final MentoringService mentoringService;

    @PostMapping
    public MentoringResponse createMentoring(
            @RequestBody @Valid CreateMentoringRequest request,
            @AuthenticationPrincipal CustomOAuth2User customOAuth2User) {
        return mentoringService.createMentoring(request, customOAuth2User.getUser());
    }
}

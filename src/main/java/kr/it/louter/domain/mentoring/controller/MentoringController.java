package kr.it.louter.domain.mentoring.controller;

import jakarta.validation.Valid;
import kr.it.louter.domain.auth.data.CustomOAuth2User;
import kr.it.louter.domain.auth.entity.Role;
import kr.it.louter.domain.mentoring.dto.request.CreateMentoringRequest;
import kr.it.louter.domain.mentoring.dto.request.UpdateMentoringRequest;
import kr.it.louter.domain.mentoring.dto.response.MentoringResponse;
import kr.it.louter.domain.mentoring.entity.MentoringMember;
import kr.it.louter.domain.mentoring.service.MentoringService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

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

    @PostMapping("/{mentoringId}/members/{userId}")
    public ResponseEntity<Void> addMember (
            @PathVariable @Valid Long mentoringId,
            @PathVariable @Valid Long userId,
            @AuthenticationPrincipal CustomOAuth2User customOAuth2User
    ) {
        mentoringService.addMember(mentoringId, userId, customOAuth2User.getUser());
        return ResponseEntity.ok().build();
    }

    @GetMapping
    public List<MentoringResponse> getMentorings(@AuthenticationPrincipal CustomOAuth2User customOAuth2User) {
        return mentoringService.getMentorings(customOAuth2User.getUser());
    }

    @GetMapping("/{mentoringId}/members")
    public List<MentoringMember> getMembers
            (@PathVariable Long mentoringId,
             @RequestParam Role role) {
        return mentoringService.getMembers(mentoringId, role);
    }

    @PutMapping("/{mentoringId}")
    public MentoringResponse updateMentoringName(
            @PathVariable Long mentoringId,
            @RequestBody @Valid UpdateMentoringRequest request) {
        return mentoringService.updateMentoringName(mentoringId, request);
    }

    @DeleteMapping("/{mentoringId}/members/{userId}")
    public ResponseEntity<Void> deleteMember(
            @PathVariable Long mentoringId,
            @PathVariable Long userId,
            @AuthenticationPrincipal CustomOAuth2User customOAuth2User) {
        mentoringService.deleteMember(mentoringId, userId, customOAuth2User.getUser());
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{mentoringId}")
    public ResponseEntity<Void> deleteMentoring(@PathVariable Long mentoringId) {
        mentoringService.deleteMentoring(mentoringId);
        return ResponseEntity.noContent().build();
    }
}

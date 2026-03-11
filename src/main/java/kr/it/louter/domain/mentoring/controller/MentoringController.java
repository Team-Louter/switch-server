package kr.it.louter.domain.mentoring.controller;

import jakarta.validation.Valid;
import kr.it.louter.domain.auth.entity.Role;
import kr.it.louter.domain.mentoring.dto.request.MentoringRequest;
import kr.it.louter.domain.mentoring.dto.response.MentoringMemberResponse;
import kr.it.louter.domain.mentoring.dto.response.MentoringResponse;
import kr.it.louter.domain.mentoring.entity.MentoringMember;
import kr.it.louter.domain.mentoring.service.MentoringService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/mentoring")
public class MentoringController {

    private final MentoringService mentoringService;

    @PostMapping
    public MentoringResponse createMentoring(
            @RequestBody @Valid MentoringRequest request) {
        return mentoringService.createMentoring(request);
    }


    @GetMapping
    public List<MentoringResponse> getMentorings() {
        return mentoringService.getMentorings();
    }

    @GetMapping("/{mentoringId}/members")
    public List<MentoringMemberResponse> getMembers
            (@PathVariable Long mentoringId,
             @RequestParam Role role) {
        return mentoringService.getMembers(mentoringId, role);
    }

    @PutMapping("/{mentoringId}")
    public MentoringResponse updateMentoring(
            @PathVariable Long mentoringId,
            @RequestBody @Valid MentoringRequest request) {
        return mentoringService.updateMentoring(mentoringId, request);
    }

    @DeleteMapping("/{mentoringId}")
    public ResponseEntity<Void> deleteMentoring(@PathVariable Long mentoringId) {
        mentoringService.deleteMentoring(mentoringId);
        return ResponseEntity.noContent().build();
    }
}

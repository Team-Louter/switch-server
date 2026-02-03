package kr.it.louter.domain.admin.controller;

import kr.it.louter.domain.admin.dto.request.ChangeRoleRequest;
import kr.it.louter.domain.admin.dto.request.QuitMemberRequest;
import kr.it.louter.domain.admin.dto.response.AdminMemberResponse;
import kr.it.louter.domain.admin.service.MemberService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/members")
public class MemberController {
    private final MemberService memberService;

    @GetMapping
    public List<AdminMemberResponse> getMembers(@RequestParam(required = false) String keyword) {
        return memberService.getMembers(keyword);
    }

    @GetMapping("/{userId}/email")
    public String getUserEmail(@PathVariable Long userId) {
        return memberService.getUserEmail(userId);
    }

    @PutMapping("/role")
    public AdminMemberResponse changeRole(@RequestBody ChangeRoleRequest request) {
        return memberService.changeRole(request);
    }

    @DeleteMapping
    public void quitMembers(@RequestBody QuitMemberRequest request) {
        memberService.QuitMembers(request);
    }
}

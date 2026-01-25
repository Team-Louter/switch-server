package kr.it.louter.domain.member.controller;

import kr.it.louter.domain.member.dto.request.ChangeRoleRequest;
import kr.it.louter.domain.member.dto.request.QuitMemberRequest;
import kr.it.louter.domain.member.dto.response.MemberResponse;
import kr.it.louter.domain.member.service.MemberService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/members")
public class MemberController {
    private final MemberService memberService;

    @GetMapping
    public List<MemberResponse> getMembers(@RequestParam(required = false) String keyword) {
        return memberService.getMembers(keyword);
    }

    @GetMapping("/{userId}/email")
    public String getUserEmail(@PathVariable Long userId) {
        return memberService.getUserEmail(userId);
    }

    @PutMapping("/role")
    public MemberResponse changeRole(@RequestBody ChangeRoleRequest request) {
        return memberService.changeRole(request);
    }

    @DeleteMapping
    public void quitMembers(@RequestBody QuitMemberRequest request) {
        memberService.QuitMembers(request);
    }
}

package kr.it.louter.domain.admin.controller;

import kr.it.louter.domain.admin.dto.request.ChangeRoleRequest;
import kr.it.louter.domain.admin.dto.request.QuitMemberRequest;
import kr.it.louter.domain.admin.dto.response.AdminResponse;
import kr.it.louter.domain.admin.service.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/admin/members")
public class AdminController {
    private final AdminService memberService;

    @GetMapping
    public List<AdminResponse> getMembers(@RequestParam(required = false) String keyword) {
        return memberService.getMembers(keyword);
    }

    @GetMapping("/{userId}/email")
    public String getUserEmail(@PathVariable Long userId) {
        return memberService.getUserEmail(userId);
    }

    @PutMapping("/role")
    public AdminResponse changeRole(@RequestBody ChangeRoleRequest request) {
        return memberService.changeRole(request);
    }

    @DeleteMapping
    public void quitMembers(@RequestBody QuitMemberRequest request) {
        memberService.QuitMembers(request);
    }
}

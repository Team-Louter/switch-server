package kr.it.louter.domain.admin.controller;

import kr.it.louter.domain.admin.dto.response.AdminMemberResponse;
import kr.it.louter.domain.admin.service.MemberService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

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
}

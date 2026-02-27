package kr.it.louter.domain.member.controller;

import kr.it.louter.domain.member.dto.response.MemberResponse;
import kr.it.louter.domain.member.service.MemberService;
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
    private final MemberService mainService;

    @GetMapping
    public List<MemberResponse> getMembers(
            @RequestParam(required = false) Integer generation,
            @RequestParam(required = false) String keyword
    ) {
        return mainService.getMembers(generation, keyword);
    }
}

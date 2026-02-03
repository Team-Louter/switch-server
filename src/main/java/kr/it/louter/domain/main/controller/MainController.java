package kr.it.louter.domain.main.controller;

import kr.it.louter.domain.main.dto.response.MainMemberResponse;
import kr.it.louter.domain.main.service.MainService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/main")
public class MainController {
    private final MainService mainService;

    @GetMapping("/members")
    public List<MainMemberResponse> getMembers(
            @RequestParam(required = false) Integer generation
    ) {
        return mainService.getMembers(generation);
    }
}

package kr.it.louter.global.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class TestPageController {
    @GetMapping("/oauth-test")
    public String oauthTest() {
        return "oauth-test";
    }

    @GetMapping("/extra-signup")
    public String extraSignup() {
        return "extra-signup";
    }
}

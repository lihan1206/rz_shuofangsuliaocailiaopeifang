package com.ruanzhu.formula.controller;

import com.ruanzhu.formula.dto.AuthDtos.DashboardStatsResponse;
import com.ruanzhu.formula.dto.AuthDtos.MeResponse;
import com.ruanzhu.formula.service.UserService;
import java.security.Principal;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/me")
    public MeResponse me(Principal principal) {
        return userService.me(principal.getName());
    }

    @GetMapping("/stats")
    public DashboardStatsResponse stats(Authentication authentication) {
        return userService.stats();
    }
}

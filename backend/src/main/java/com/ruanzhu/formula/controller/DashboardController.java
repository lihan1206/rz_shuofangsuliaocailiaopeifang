package com.ruanzhu.formula.controller;

import com.ruanzhu.formula.dto.AuthDtos.DashboardStatsResponse;
import com.ruanzhu.formula.service.UserService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final UserService userService;

    public DashboardController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/stats")
    public DashboardStatsResponse stats() {
        return userService.stats();
    }
}

package com.ruanzhu.formula.dto;

public class AuthDtos {

    public record MeResponse(String username, String displayName, String role) {
    }

    public record LoginResponse(String username, String displayName, String role) {
    }

    public record DashboardStatsResponse(long materialCount, long formulaCount, long publishedFormulaCount, long userCount) {
    }
}

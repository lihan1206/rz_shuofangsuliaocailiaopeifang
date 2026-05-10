package com.ruanzhu.formula.service;

import com.ruanzhu.formula.dto.AuthDtos.DashboardStatsResponse;
import com.ruanzhu.formula.dto.AuthDtos.MeResponse;
import com.ruanzhu.formula.exception.BusinessException;
import com.ruanzhu.formula.repository.AppUserRepository;
import com.ruanzhu.formula.repository.FormulaRepository;
import com.ruanzhu.formula.repository.MaterialRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final AppUserRepository userRepository;
    private final MaterialRepository materialRepository;
    private final FormulaRepository formulaRepository;

    public UserService(AppUserRepository userRepository,
                       MaterialRepository materialRepository,
                       FormulaRepository formulaRepository) {
        this.userRepository = userRepository;
        this.materialRepository = materialRepository;
        this.formulaRepository = formulaRepository;
    }

    @Transactional(readOnly = true)
    public MeResponse me(String username) {
        return userRepository.findByUsername(username)
                .map(user -> new MeResponse(user.getUsername(), user.getDisplayName(), user.getRole()))
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "用户不存在"));
    }

    @Transactional(readOnly = true)
    public DashboardStatsResponse stats() {
        long materialCount = materialRepository.count();
        long formulaCount = formulaRepository.count();
        long publishedFormulaCount = formulaRepository.findAll().stream()
                .filter(formula -> "已发布".equals(formula.getStatus()))
                .count();
        long userCount = userRepository.count();
        return new DashboardStatsResponse(materialCount, formulaCount, publishedFormulaCount, userCount);
    }
}

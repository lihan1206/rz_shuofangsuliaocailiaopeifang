package com.ruanzhu.formula.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class FormulaDtos {

    public record FormulaComponentRequest(
            @NotNull(message = "请选择原材料")
            Long materialId,
            @NotNull(message = "比例不能为空")
            @DecimalMin(value = "0.01", message = "比例必须大于 0")
            BigDecimal ratioPercent) {
    }

    public record FormulaRequest(
            @NotBlank(message = "配方名称不能为空")
            String name,
            String description,
            @NotEmpty(message = "至少添加一种原材料")
            @Valid
            List<FormulaComponentRequest> components) {
    }

    public record FormulaComponentResponse(
            Long materialId,
            String materialName,
            String materialType,
            BigDecimal ratioPercent) {
    }

    public record FormulaAnalysisResponse(
            BigDecimal density,
            BigDecimal tensileStrength,
            BigDecimal heatResistance,
            BigDecimal processability,
            BigDecimal cost,
            String summary,
            LocalDateTime analyzedAt) {
    }

    public record FormulaResponse(
            Long id,
            String name,
            String description,
            String status,
            String createdBy,
            List<FormulaComponentResponse> components,
            FormulaAnalysisResponse analysis,
            LocalDateTime createdAt,
            LocalDateTime updatedAt) {
    }
}

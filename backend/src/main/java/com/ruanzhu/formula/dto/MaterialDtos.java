package com.ruanzhu.formula.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class MaterialDtos {

    public record MaterialRequest(
            @NotBlank(message = "原材料名称不能为空")
            String name,
            @NotBlank(message = "材料类型不能为空")
            String type,
            @NotNull(message = "密度不能为空")
            @DecimalMin(value = "0.0001", message = "密度必须大于 0")
            BigDecimal density,
            @NotNull(message = "单价不能为空")
            @DecimalMin(value = "0.00", inclusive = false, message = "单价必须大于 0")
            BigDecimal price,
            @NotNull(message = "拉伸强度不能为空")
            BigDecimal tensileStrength,
            @NotNull(message = "耐热温度不能为空")
            BigDecimal heatResistance,
            @NotNull(message = "加工性不能为空")
            BigDecimal processability,
            String description) {
    }

    public record MaterialResponse(
            Long id,
            String name,
            String type,
            BigDecimal density,
            BigDecimal price,
            BigDecimal tensileStrength,
            BigDecimal heatResistance,
            BigDecimal processability,
            String description,
            LocalDateTime createdAt,
            LocalDateTime updatedAt) {
    }
}

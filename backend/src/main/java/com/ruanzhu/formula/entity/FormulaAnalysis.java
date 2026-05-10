package com.ruanzhu.formula.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "formula_analysis")
public class FormulaAnalysis {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "formula_id", nullable = false, unique = true)
    private Formula formula;

    @Column(nullable = false, precision = 12, scale = 4)
    private BigDecimal density;

    @Column(nullable = false, precision = 12, scale = 4)
    private BigDecimal tensileStrength;

    @Column(nullable = false, precision = 12, scale = 4)
    private BigDecimal heatResistance;

    @Column(nullable = false, precision = 12, scale = 4)
    private BigDecimal processability;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal cost;

    @Column(length = 500)
    private String summary;

    @Column(nullable = false)
    private LocalDateTime analyzedAt;

    public static FormulaAnalysis from(Formula formula,
                                       BigDecimal density,
                                       BigDecimal tensileStrength,
                                       BigDecimal heatResistance,
                                       BigDecimal processability,
                                       BigDecimal cost,
                                       String summary) {
        FormulaAnalysis analysis = new FormulaAnalysis();
        analysis.setFormula(formula);
        analysis.setDensity(density);
        analysis.setTensileStrength(tensileStrength);
        analysis.setHeatResistance(heatResistance);
        analysis.setProcessability(processability);
        analysis.setCost(cost);
        analysis.setSummary(summary);
        analysis.setAnalyzedAt(LocalDateTime.now());
        return analysis;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Formula getFormula() {
        return formula;
    }

    public void setFormula(Formula formula) {
        this.formula = formula;
    }

    public BigDecimal getDensity() {
        return density;
    }

    public void setDensity(BigDecimal density) {
        this.density = density;
    }

    public BigDecimal getTensileStrength() {
        return tensileStrength;
    }

    public void setTensileStrength(BigDecimal tensileStrength) {
        this.tensileStrength = tensileStrength;
    }

    public BigDecimal getHeatResistance() {
        return heatResistance;
    }

    public void setHeatResistance(BigDecimal heatResistance) {
        this.heatResistance = heatResistance;
    }

    public BigDecimal getProcessability() {
        return processability;
    }

    public void setProcessability(BigDecimal processability) {
        this.processability = processability;
    }

    public BigDecimal getCost() {
        return cost;
    }

    public void setCost(BigDecimal cost) {
        this.cost = cost;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public LocalDateTime getAnalyzedAt() {
        return analyzedAt;
    }

    public void setAnalyzedAt(LocalDateTime analyzedAt) {
        this.analyzedAt = analyzedAt;
    }
}

package com.ruanzhu.formula.service;

import com.ruanzhu.formula.dto.FormulaDtos.FormulaAnalysisResponse;
import com.ruanzhu.formula.dto.FormulaDtos.FormulaComponentRequest;
import com.ruanzhu.formula.dto.FormulaDtos.FormulaComponentResponse;
import com.ruanzhu.formula.dto.FormulaDtos.FormulaRequest;
import com.ruanzhu.formula.dto.FormulaDtos.FormulaResponse;
import com.ruanzhu.formula.entity.Formula;
import com.ruanzhu.formula.entity.FormulaAnalysis;
import com.ruanzhu.formula.entity.FormulaComponent;
import com.ruanzhu.formula.entity.Material;
import com.ruanzhu.formula.exception.BusinessException;
import com.ruanzhu.formula.repository.FormulaAnalysisRepository;
import com.ruanzhu.formula.repository.FormulaComponentRepository;
import com.ruanzhu.formula.repository.FormulaRepository;
import com.ruanzhu.formula.repository.MaterialRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FormulaService {

    private final FormulaRepository formulaRepository;
    private final MaterialRepository materialRepository;
    private final FormulaAnalysisRepository formulaAnalysisRepository;
    private final FormulaComponentRepository formulaComponentRepository;

    public FormulaService(FormulaRepository formulaRepository,
                          MaterialRepository materialRepository,
                          FormulaAnalysisRepository formulaAnalysisRepository,
                          FormulaComponentRepository formulaComponentRepository) {
        this.formulaRepository = formulaRepository;
        this.materialRepository = materialRepository;
        this.formulaAnalysisRepository = formulaAnalysisRepository;
        this.formulaComponentRepository = formulaComponentRepository;
    }

    @Transactional(readOnly = true)
    public List<FormulaResponse> list(String keyword) {
        List<Formula> formulas = (keyword == null || keyword.isBlank())
                ? formulaRepository.findAll()
                : formulaRepository.findByNameContainingIgnoreCase(keyword);
        formulas.sort(Comparator.comparing(Formula::getUpdatedAt).reversed());
        return formulas.stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public FormulaResponse get(Long id) {
        return toResponse(findFormula(id));
    }

    @Transactional
    public FormulaResponse create(FormulaRequest request, String username) {
        if (formulaRepository.existsByNameIgnoreCase(request.name().trim())) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "配方名称已存在");
        }
        Formula formula = new Formula();
        formula.setName(request.name().trim());
        formula.setDescription(request.description());
        formula.setStatus("草稿");
        formula.setCreatedBy(username);
        applyComponents(formula, request.components());
        Formula saved = formulaRepository.save(formula);
        saveAnalysis(saved);
        return toResponse(saved);
    }

    @Transactional
    public FormulaResponse update(Long id, FormulaRequest request) {
        Formula formula = findFormula(id);
        formulaRepository.findByNameIgnoreCase(request.name().trim())
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new BusinessException(HttpStatus.BAD_REQUEST, "配方名称已存在");
                });
        formula.setName(request.name().trim());
        formula.setDescription(request.description());
        applyComponents(formula, request.components());
        Formula saved = formulaRepository.save(formula);
        saveAnalysis(saved);
        return toResponse(saved);
    }

    @Transactional
    public void delete(Long id) {
        Formula formula = findFormula(id);
        formulaAnalysisRepository.findByFormulaId(formula.getId()).ifPresent(formulaAnalysisRepository::delete);
        formulaRepository.delete(formula);
    }

    @Transactional
    public FormulaAnalysisResponse analyze(Long id) {
        Formula formula = findFormula(id);
        FormulaAnalysis analysis = saveAnalysis(formula);
        return toAnalysisResponse(analysis);
    }

    @Transactional(readOnly = true)
    public List<FormulaAnalysisResponse> analysisList(String keyword) {
        return list(keyword).stream()
                .map(FormulaResponse::analysis)
                .filter(java.util.Objects::nonNull)
                .toList();
    }

    private Formula findFormula(Long id) {
        return formulaRepository.findById(id)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "配方不存在"));
    }

    private void applyComponents(Formula formula, List<FormulaComponentRequest> requests) {
        if (requests == null || requests.isEmpty()) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "至少添加一种原材料");
        }
        BigDecimal sum = BigDecimal.ZERO;
        List<FormulaComponent> components = new ArrayList<>();
        for (FormulaComponentRequest request : requests) {
            Material material = materialRepository.findById(request.materialId())
                    .orElseThrow(() -> new BusinessException(HttpStatus.BAD_REQUEST, "所选原材料不存在"));
            FormulaComponent component = new FormulaComponent();
            component.setFormula(formula);
            component.setMaterial(material);
            component.setRatioPercent(request.ratioPercent().setScale(2, RoundingMode.HALF_UP));
            components.add(component);
            sum = sum.add(request.ratioPercent());
        }
        if (sum.compareTo(new BigDecimal("100")) != 0) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "所有原材料比例之和必须等于 100");
        }
        formula.clearComponents();
        components.forEach(formula::addComponent);
    }

    private FormulaAnalysis saveAnalysis(Formula formula) {
        FormulaAnalysis analysis = formulaAnalysisRepository.findByFormulaId(formula.getId()).orElseGet(FormulaAnalysis::new);
        analysis.setFormula(formula);

        BigDecimal density = weightedAverage(formula, Material::getDensity);
        BigDecimal tensileStrength = weightedAverage(formula, Material::getTensileStrength);
        BigDecimal heatResistance = weightedAverage(formula, Material::getHeatResistance);
        BigDecimal processability = weightedAverage(formula, Material::getProcessability);
        BigDecimal cost = formula.getComponents().stream()
                .map(component -> component.getMaterial().getPrice()
                        .multiply(component.getRatioPercent())
                        .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        analysis.setDensity(density);
        analysis.setTensileStrength(tensileStrength);
        analysis.setHeatResistance(heatResistance);
        analysis.setProcessability(processability);
        analysis.setCost(cost);
        analysis.setSummary(buildSummary(density, tensileStrength, heatResistance, processability, cost));
        analysis.setAnalyzedAt(java.time.LocalDateTime.now());
        return formulaAnalysisRepository.save(analysis);
    }

    private BigDecimal weightedAverage(Formula formula, java.util.function.Function<Material, BigDecimal> mapper) {
        return formula.getComponents().stream()
                .map(component -> mapper.apply(component.getMaterial())
                        .multiply(component.getRatioPercent())
                        .divide(new BigDecimal("100"), 4, RoundingMode.HALF_UP))
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(4, RoundingMode.HALF_UP);
    }

    private String buildSummary(BigDecimal density, BigDecimal tensileStrength, BigDecimal heatResistance,
                                BigDecimal processability, BigDecimal cost) {
        StringBuilder builder = new StringBuilder();
        builder.append("综合密度约 ").append(density).append("，");
        builder.append("拉伸强度约 ").append(tensileStrength).append("，");
        builder.append("耐热性约 ").append(heatResistance).append("，");
        builder.append("加工性约 ").append(processability).append("，");
        builder.append("配方成本约 ").append(cost).append(" 元/公斤。");
        if (processability.compareTo(new BigDecimal("85")) >= 0) {
            builder.append(" 该配方加工性能较好。");
        } else {
            builder.append(" 该配方可继续优化加工流动性。");
        }
        return builder.toString();
    }

    private FormulaResponse toResponse(Formula formula) {
        FormulaAnalysis analysis = formulaAnalysisRepository.findByFormulaId(formula.getId()).orElse(null);
        List<FormulaComponentResponse> components = formula.getComponents().stream()
                .map(component -> new FormulaComponentResponse(
                        component.getMaterial().getId(),
                        component.getMaterial().getName(),
                        component.getMaterial().getType(),
                        component.getRatioPercent()))
                .toList();
        return new FormulaResponse(
                formula.getId(),
                formula.getName(),
                formula.getDescription(),
                formula.getStatus(),
                formula.getCreatedBy(),
                components,
                analysis == null ? null : toAnalysisResponse(analysis),
                formula.getCreatedAt(),
                formula.getUpdatedAt());
    }

    private FormulaAnalysisResponse toAnalysisResponse(FormulaAnalysis analysis) {
        return new FormulaAnalysisResponse(
                analysis.getDensity(),
                analysis.getTensileStrength(),
                analysis.getHeatResistance(),
                analysis.getProcessability(),
                analysis.getCost(),
                analysis.getSummary(),
                analysis.getAnalyzedAt());
    }
}

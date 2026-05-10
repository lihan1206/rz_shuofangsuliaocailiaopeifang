package com.ruanzhu.formula.service;

import com.ruanzhu.formula.dto.MaterialDtos.MaterialRequest;
import com.ruanzhu.formula.dto.MaterialDtos.MaterialResponse;
import com.ruanzhu.formula.entity.Material;
import com.ruanzhu.formula.exception.BusinessException;
import com.ruanzhu.formula.repository.FormulaComponentRepository;
import com.ruanzhu.formula.repository.MaterialRepository;
import java.util.List;
import java.util.Comparator;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MaterialService {

    private final MaterialRepository materialRepository;
    private final FormulaComponentRepository formulaComponentRepository;

    public MaterialService(MaterialRepository materialRepository,
                           FormulaComponentRepository formulaComponentRepository) {
        this.materialRepository = materialRepository;
        this.formulaComponentRepository = formulaComponentRepository;
    }

    @Transactional(readOnly = true)
    public List<MaterialResponse> list(String keyword) {
        List<Material> materials = (keyword == null || keyword.isBlank())
                ? materialRepository.findAll()
                : materialRepository.findByNameContainingIgnoreCaseOrTypeContainingIgnoreCase(keyword, keyword);
        return materials.stream()
                .sorted(Comparator.comparing(Material::getUpdatedAt).reversed())
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public MaterialResponse get(Long id) {
        return toResponse(findMaterial(id));
    }

    @Transactional
    public MaterialResponse create(MaterialRequest request) {
        if (materialRepository.existsByNameIgnoreCase(request.name().trim())) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "原材料名称已存在");
        }
        Material material = new Material();
        apply(material, request);
        return toResponse(materialRepository.save(material));
    }

    @Transactional
    public MaterialResponse update(Long id, MaterialRequest request) {
        Material material = findMaterial(id);
        materialRepository.findByNameIgnoreCase(request.name().trim())
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new BusinessException(HttpStatus.BAD_REQUEST, "原材料名称已存在");
                });
        apply(material, request);
        return toResponse(materialRepository.save(material));
    }

    @Transactional
    public void delete(Long id) {
        Material material = findMaterial(id);
        long usageCount = formulaComponentRepository.countByMaterialId(material.getId());
        if (usageCount > 0) {
            throw new BusinessException(HttpStatus.CONFLICT, "该原材料已被配方引用，不能删除");
        }
        materialRepository.delete(material);
    }

    private Material findMaterial(Long id) {
        return materialRepository.findById(id)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "原材料不存在"));
    }

    private void apply(Material material, MaterialRequest request) {
        material.setName(request.name().trim());
        material.setType(request.type().trim());
        material.setDensity(request.density());
        material.setPrice(request.price());
        material.setTensileStrength(request.tensileStrength());
        material.setHeatResistance(request.heatResistance());
        material.setProcessability(request.processability());
        material.setDescription(request.description());
    }

    private MaterialResponse toResponse(Material material) {
        return new MaterialResponse(
                material.getId(),
                material.getName(),
                material.getType(),
                material.getDensity(),
                material.getPrice(),
                material.getTensileStrength(),
                material.getHeatResistance(),
                material.getProcessability(),
                material.getDescription(),
                material.getCreatedAt(),
                material.getUpdatedAt()
        );
    }
}

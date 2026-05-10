package com.ruanzhu.formula.repository;

import com.ruanzhu.formula.entity.FormulaComponent;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FormulaComponentRepository extends JpaRepository<FormulaComponent, Long> {
    long countByMaterialId(Long materialId);
}

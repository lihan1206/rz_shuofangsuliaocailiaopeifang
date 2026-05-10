package com.ruanzhu.formula.repository;

import com.ruanzhu.formula.entity.FormulaAnalysis;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FormulaAnalysisRepository extends JpaRepository<FormulaAnalysis, Long> {
    Optional<FormulaAnalysis> findByFormulaId(Long formulaId);
}

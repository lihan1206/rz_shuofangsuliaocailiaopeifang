package com.ruanzhu.formula.repository;

import com.ruanzhu.formula.entity.Formula;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FormulaRepository extends JpaRepository<Formula, Long> {
    List<Formula> findByNameContainingIgnoreCase(String name);
    java.util.Optional<Formula> findByNameIgnoreCase(String name);
    boolean existsByNameIgnoreCase(String name);
}

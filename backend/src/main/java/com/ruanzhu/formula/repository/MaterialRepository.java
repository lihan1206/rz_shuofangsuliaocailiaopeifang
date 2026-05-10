package com.ruanzhu.formula.repository;

import com.ruanzhu.formula.entity.Material;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MaterialRepository extends JpaRepository<Material, Long> {
    Optional<Material> findByName(String name);
    Optional<Material> findByNameIgnoreCase(String name);
    List<Material> findByNameContainingIgnoreCaseOrTypeContainingIgnoreCase(String name, String type);
    boolean existsByNameIgnoreCase(String name);
}

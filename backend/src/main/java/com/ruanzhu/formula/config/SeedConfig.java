package com.ruanzhu.formula.config;

import com.ruanzhu.formula.entity.*;
import com.ruanzhu.formula.repository.*;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class SeedConfig {

    @Bean
    CommandLineRunner seedData(AppUserRepository userRepository,
                               MaterialRepository materialRepository,
                               FormulaRepository formulaRepository,
                               FormulaAnalysisRepository formulaAnalysisRepository,
                               PasswordEncoder passwordEncoder) {
        return args -> {
            seedUsers(userRepository, passwordEncoder);
            seedMaterials(materialRepository);
            seedFormulas(formulaRepository, formulaAnalysisRepository, materialRepository);
        };
    }

    private void seedUsers(AppUserRepository userRepository, PasswordEncoder passwordEncoder) {
        if (userRepository.count() > 0) {
            return;
        }
        AppUser admin = new AppUser();
        admin.setUsername("admin");
        admin.setPassword(passwordEncoder.encode("123456"));
        admin.setRole("ADMIN");
        admin.setEnabled(true);
        admin.setDisplayName("系统管理员");

        AppUser user = new AppUser();
        user.setUsername("user");
        user.setPassword(passwordEncoder.encode("123456"));
        user.setRole("USER");
        user.setEnabled(true);
        user.setDisplayName("普通用户");

        userRepository.saveAll(List.of(admin, user));
    }

    private void seedMaterials(MaterialRepository materialRepository) {
        if (materialRepository.count() > 0) {
            return;
        }

        materialRepository.saveAll(List.of(
                createMaterial("聚丙烯树脂 PP-203", "树脂", "0.90", "11200", "28", "95", "82", "通用级聚丙烯，适合注塑与挤出"),
                createMaterial("抗氧剂 1010", "添加剂", "1.05", "46000", "0", "220", "90", "提升热氧稳定性"),
                createMaterial("滑石粉 1250目", "填料", "2.70", "1800", "4", "400", "60", "增强刚性并降低成本"),
                createMaterial("增韧剂 POE", "助剂", "0.86", "16800", "18", "70", "94", "改善低温冲击性能"),
                createMaterial("色母粒 黑色", "色母", "1.20", "13500", "2", "180", "88", "用于着色与遮盖"))
        );
    }

    private void seedFormulas(FormulaRepository formulaRepository,
                              FormulaAnalysisRepository formulaAnalysisRepository,
                              MaterialRepository materialRepository) {
        if (formulaRepository.count() > 0) {
            return;
        }

        Material pp = materialRepository.findByName("聚丙烯树脂 PP-203").orElseThrow();
        Material poe = materialRepository.findByName("增韧剂 POE").orElseThrow();
        Material antioxidant = materialRepository.findByName("抗氧剂 1010").orElseThrow();
        Material talc = materialRepository.findByName("滑石粉 1250目").orElseThrow();

        Formula formula = new Formula();
        formula.setName("家电外壳基础配方");
        formula.setDescription("适用于注塑外壳，兼顾刚性和冲击性能");
        formula.setCreatedBy("admin");
        formula.setStatus("已发布");

        FormulaComponent c1 = new FormulaComponent();
        c1.setMaterial(pp);
        c1.setRatioPercent(new BigDecimal("72"));

        FormulaComponent c2 = new FormulaComponent();
        c2.setMaterial(poe);
        c2.setRatioPercent(new BigDecimal("12"));

        FormulaComponent c3 = new FormulaComponent();
        c3.setMaterial(antioxidant);
        c3.setRatioPercent(new BigDecimal("1"));

        FormulaComponent c4 = new FormulaComponent();
        c4.setMaterial(talc);
        c4.setRatioPercent(new BigDecimal("15"));

        formula.addComponent(c1);
        formula.addComponent(c2);
        formula.addComponent(c3);
        formula.addComponent(c4);

        Formula saved = formulaRepository.save(formula);
        FormulaAnalysis analysis = FormulaAnalysis.from(saved, new BigDecimal("1.01"), new BigDecimal("26.6"),
                new BigDecimal("153.5"), new BigDecimal("8.8"), new BigDecimal("10196.0"),
                "当前配方刚性较强，适合结构件使用。");
        analysis.setFormula(saved);
        formulaAnalysisRepository.save(analysis);
    }

    private Material createMaterial(String name, String type, String density, String price, String tensileStrength,
                                    String heatResistance, String processability, String description) {
        Material material = new Material();
        material.setName(name);
        material.setType(type);
        material.setDensity(new BigDecimal(density));
        material.setPrice(new BigDecimal(price));
        material.setTensileStrength(new BigDecimal(tensileStrength));
        material.setHeatResistance(new BigDecimal(heatResistance));
        material.setProcessability(new BigDecimal(processability));
        material.setDescription(description);
        return material;
    }
}

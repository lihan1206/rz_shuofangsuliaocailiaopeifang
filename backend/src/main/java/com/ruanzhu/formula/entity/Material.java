package com.ruanzhu.formula.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;

@Entity
@Table(name = "materials")
public class Material extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 120)
    private String name;

    @Column(nullable = false, length = 60)
    private String type;

    @Column(nullable = false, precision = 12, scale = 4)
    private BigDecimal density;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal price;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal tensileStrength;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal heatResistance;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal processability;

    @Column(length = 500)
    private String description;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public BigDecimal getDensity() {
        return density;
    }

    public void setDensity(BigDecimal density) {
        this.density = density;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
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

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}

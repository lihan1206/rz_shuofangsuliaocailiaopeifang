package com.ruanzhu.formula.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "formulas")
public class Formula extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 120)
    private String name;

    @Column(length = 500)
    private String description;

    @Column(nullable = false, length = 30)
    private String status;

    @Column(nullable = false, length = 60)
    private String createdBy;

    @OneToMany(mappedBy = "formula", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<FormulaComponent> components = new ArrayList<>();

    @OneToOne(mappedBy = "formula", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private FormulaAnalysis analysis;

    public void addComponent(FormulaComponent component) {
        component.setFormula(this);
        this.components.add(component);
    }

    public void clearComponents() {
        this.components.clear();
    }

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

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    public List<FormulaComponent> getComponents() {
        return components;
    }

    public void setComponents(List<FormulaComponent> components) {
        this.components = components;
    }

    public FormulaAnalysis getAnalysis() {
        return analysis;
    }

    public void setAnalysis(FormulaAnalysis analysis) {
        this.analysis = analysis;
    }
}

package com.ruanzhu.formula.controller;

import com.ruanzhu.formula.dto.FormulaDtos.FormulaAnalysisResponse;
import com.ruanzhu.formula.dto.FormulaDtos.FormulaRequest;
import com.ruanzhu.formula.dto.FormulaDtos.FormulaResponse;
import com.ruanzhu.formula.service.FormulaService;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/formulas")
public class FormulaController {

    private final FormulaService formulaService;

    public FormulaController(FormulaService formulaService) {
        this.formulaService = formulaService;
    }

    @GetMapping
    public List<FormulaResponse> list(@RequestParam(required = false) String keyword) {
        return formulaService.list(keyword);
    }

    @GetMapping("/{id}")
    public FormulaResponse get(@PathVariable Long id) {
        return formulaService.get(id);
    }

    @PostMapping
    public FormulaResponse create(@Valid @RequestBody FormulaRequest request, Principal principal) {
        return formulaService.create(request, principal.getName());
    }

    @PutMapping("/{id}")
    public FormulaResponse update(@PathVariable Long id, @Valid @RequestBody FormulaRequest request) {
        return formulaService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        formulaService.delete(id);
    }

    @PostMapping("/{id}/analyze")
    public FormulaAnalysisResponse analyze(@PathVariable Long id) {
        return formulaService.analyze(id);
    }
}

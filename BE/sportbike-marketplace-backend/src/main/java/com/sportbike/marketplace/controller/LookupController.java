package com.sportbike.marketplace.controller;

import com.sportbike.marketplace.entity.Brand;
import com.sportbike.marketplace.entity.Category;
import com.sportbike.marketplace.service.LookupService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/lookups")
@RequiredArgsConstructor
public class LookupController {
    private final LookupService lookupService;

    @GetMapping("/brands")
    public List<Brand> brands() {
        return lookupService.brands();
    }

    @PostMapping("/brands")
    @PreAuthorize("hasRole('ADMIN')")
    public Brand createBrand(@Valid @RequestBody BrandRequest request) {
        return lookupService.createBrand(request.name(), request.country(), request.logoUrl());
    }

    @PutMapping("/brands/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Brand updateBrand(@PathVariable Long id, @Valid @RequestBody BrandRequest request) {
        return lookupService.updateBrand(id, request.name(), request.country(), request.logoUrl());
    }

    @PatchMapping("/brands/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public Brand updateBrandStatus(@PathVariable Long id, @Valid @RequestBody StatusRequest request) {
        return lookupService.updateBrandStatus(id, request.active());
    }

    @GetMapping("/categories")
    public List<Category> categories() {
        return lookupService.categories();
    }

    @PostMapping("/categories")
    @PreAuthorize("hasRole('ADMIN')")
    public Category createCategory(@Valid @RequestBody CategoryRequest request) {
        return lookupService.createCategory(request.name(), request.description());
    }

    @PutMapping("/categories/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Category updateCategory(@PathVariable Long id, @Valid @RequestBody CategoryRequest request) {
        return lookupService.updateCategory(id, request.name(), request.description());
    }

    @PatchMapping("/categories/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public Category updateCategoryStatus(@PathVariable Long id, @Valid @RequestBody StatusRequest request) {
        return lookupService.updateCategoryStatus(id, request.active());
    }

    public record BrandRequest(@NotBlank String name, String country, String logoUrl) {
    }

    public record CategoryRequest(@NotBlank String name, String description) {
    }

    public record StatusRequest(@NotNull Boolean active) {
    }
}

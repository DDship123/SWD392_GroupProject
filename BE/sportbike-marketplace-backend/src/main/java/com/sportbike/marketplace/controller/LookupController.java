package com.sportbike.marketplace.controller;

import com.sportbike.marketplace.entity.Brand;
import com.sportbike.marketplace.entity.Category;
import com.sportbike.marketplace.service.LookupService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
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

    @GetMapping("/categories")
    public List<Category> categories() {
        return lookupService.categories();
    }
}

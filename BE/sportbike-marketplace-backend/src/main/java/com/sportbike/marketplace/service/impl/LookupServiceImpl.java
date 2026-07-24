package com.sportbike.marketplace.service.impl;

import com.sportbike.marketplace.service.LookupService;


import com.sportbike.marketplace.entity.Brand;
import com.sportbike.marketplace.entity.Category;
import com.sportbike.marketplace.exception.BusinessException;
import com.sportbike.marketplace.repository.BrandRepository;
import com.sportbike.marketplace.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class LookupServiceImpl implements LookupService {
    private final BrandRepository brandRepository;
    private final CategoryRepository categoryRepository;

    @Transactional(readOnly = true)
    public List<Brand> brands() {
        return brandRepository.findByActiveTrueOrderByNameAsc();
    }

    @Transactional(readOnly = true)
    public List<Category> categories() {
        return categoryRepository.findByActiveTrueOrderByNameAsc();
    }

    @Transactional
    public Brand createBrand(String name, String country) {
        if (brandRepository.existsByNameIgnoreCase(name)) {
            throw new BusinessException("Thương hiệu đã tồn tại");
        }
        Brand brand = new Brand();
        brand.setName(name.trim());
        brand.setCountry(country);
        return brandRepository.save(brand);
    }

    @Transactional
    public Category createCategory(String name, String description) {
        if (categoryRepository.existsByNameIgnoreCase(name)) {
            throw new BusinessException("Loại xe đã tồn tại");
        }
        Category category = new Category();
        category.setName(name.trim());
        category.setDescription(description);
        return categoryRepository.save(category);
    }
}

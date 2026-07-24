package com.sportbike.marketplace.service.impl;

import com.sportbike.marketplace.service.LookupService;
import com.sportbike.marketplace.entity.Brand;
import com.sportbike.marketplace.entity.Category;
import com.sportbike.marketplace.exception.BusinessException;
import com.sportbike.marketplace.exception.ResourceNotFoundException;
import com.sportbike.marketplace.repository.BrandRepository;
import com.sportbike.marketplace.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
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
    public Brand createBrand(String name, String country, String logoUrl) {
        ensureBrandNameAvailable(name, null);
        Brand brand = new Brand();
        brand.setName(name.trim());
        brand.setCountry(trimToNull(country));
        brand.setLogoUrl(trimToNull(logoUrl));
        return brandRepository.save(brand);
    }

    @Transactional
    public Brand updateBrand(Long id, String name, String country, String logoUrl) {
        Brand brand = brandRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy thương hiệu"));
        ensureBrandNameAvailable(name, id);
        brand.setName(name.trim());
        brand.setCountry(trimToNull(country));
        brand.setLogoUrl(trimToNull(logoUrl));
        return brandRepository.save(brand);
    }

    @Transactional
    public Brand updateBrandStatus(Long id, boolean active) {
        Brand brand = brandRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy thương hiệu"));
        brand.setActive(active);
        return brandRepository.save(brand);
    }

    @Transactional
    public Category createCategory(String name, String description) {
        ensureCategoryNameAvailable(name, null);
        Category category = new Category();
        category.setName(name.trim());
        category.setDescription(trimToNull(description));
        return categoryRepository.save(category);
    }

    @Transactional
    public Category updateCategory(Long id, String name, String description) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy loại xe"));
        ensureCategoryNameAvailable(name, id);
        category.setName(name.trim());
        category.setDescription(trimToNull(description));
        return categoryRepository.save(category);
    }

    @Transactional
    public Category updateCategoryStatus(Long id, boolean active) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy loại xe"));
        category.setActive(active);
        return categoryRepository.save(category);
    }

    private void ensureBrandNameAvailable(String name, Long currentId) {
        brandRepository.findByNameIgnoreCase(name.trim())
                .filter(existing -> !existing.getId().equals(currentId))
                .ifPresent(existing -> {
                    throw new BusinessException("Thương hiệu đã tồn tại", HttpStatus.CONFLICT);
                });
    }

    private void ensureCategoryNameAvailable(String name, Long currentId) {
        categoryRepository.findByNameIgnoreCase(name.trim())
                .filter(existing -> !existing.getId().equals(currentId))
                .ifPresent(existing -> {
                    throw new BusinessException("Loại xe đã tồn tại", HttpStatus.CONFLICT);
                });
    }

    private String trimToNull(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        return value.trim();
    }
}

package com.sportbike.marketplace.service;

import com.sportbike.marketplace.entity.Brand;
import com.sportbike.marketplace.entity.Category;

import java.util.List;

public interface LookupService {
    List<Brand> brands();
    List<Category> categories();
    Brand createBrand(String name, String country, String logoUrl);
    Brand updateBrand(Long id, String name, String country, String logoUrl);
    Brand updateBrandStatus(Long id, boolean active);
    Category createCategory(String name, String description);
    Category updateCategory(Long id, String name, String description);
    Category updateCategoryStatus(Long id, boolean active);
}

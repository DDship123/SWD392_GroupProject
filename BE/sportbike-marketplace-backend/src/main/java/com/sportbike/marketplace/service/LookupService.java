package com.sportbike.marketplace.service;

import com.sportbike.marketplace.entity.Brand;
import com.sportbike.marketplace.entity.Category;
import com.sportbike.marketplace.exception.BusinessException;
import com.sportbike.marketplace.repository.BrandRepository;
import com.sportbike.marketplace.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

public interface LookupService {
    List<Brand> brands();
    List<Category> categories();
    Brand createBrand(String name, String country);
    Category createCategory(String name, String description);
}

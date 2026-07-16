package com.sportbike.marketplace.repository;

import com.sportbike.marketplace.entity.Brand;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface BrandRepository extends JpaRepository<Brand, Long> {
    List<Brand> findByActiveTrueOrderByNameAsc();
    boolean existsByNameIgnoreCase(String name);
}

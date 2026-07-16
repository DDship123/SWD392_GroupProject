package com.sportbike.marketplace.repository;

import com.sportbike.marketplace.entity.Bicycle;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface BicycleRepository extends JpaRepository<Bicycle, UUID> {
}

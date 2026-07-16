package com.sportbike.marketplace.repository;

import com.sportbike.marketplace.entity.SellerProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface SellerProfileRepository extends JpaRepository<SellerProfile, UUID> {
}

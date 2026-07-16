package com.sportbike.marketplace.repository;

import com.sportbike.marketplace.entity.BuyerProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface BuyerProfileRepository extends JpaRepository<BuyerProfile, UUID> {
}

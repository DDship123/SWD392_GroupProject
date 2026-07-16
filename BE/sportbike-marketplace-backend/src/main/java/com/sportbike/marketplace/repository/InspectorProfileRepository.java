package com.sportbike.marketplace.repository;

import com.sportbike.marketplace.entity.InspectorProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface InspectorProfileRepository extends JpaRepository<InspectorProfile, UUID> {
}

package com.sportbike.marketplace.repository;

import com.sportbike.marketplace.entity.ServiceFee;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface ServiceFeeRepository extends JpaRepository<ServiceFee, Long> {
    Optional<ServiceFee> findFirstByActiveTrueOrderByEffectiveFromDesc();
}

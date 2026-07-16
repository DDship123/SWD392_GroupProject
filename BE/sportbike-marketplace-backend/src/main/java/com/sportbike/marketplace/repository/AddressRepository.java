package com.sportbike.marketplace.repository;

import com.sportbike.marketplace.entity.Address;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface AddressRepository extends JpaRepository<Address, UUID> {
    List<Address> findByUser_IdOrderByIsDefaultDesc(UUID userId);
}

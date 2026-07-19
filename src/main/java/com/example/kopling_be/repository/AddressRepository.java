package com.example.kopling_be.repository;

import com.example.kopling_be.entity.Address;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface AddressRepository extends JpaRepository<Address, UUID> {
    Page<Address> findByUserId(UUID userId, Pageable pageable);
    List<Address> findByUserId(UUID userId);
    List<Address> findByUserIdAndIsDefaultTrue(UUID userId);
}

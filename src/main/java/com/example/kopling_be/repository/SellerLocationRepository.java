package com.example.kopling_be.repository;

import com.example.kopling_be.entity.SellerLocation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface SellerLocationRepository extends JpaRepository<SellerLocation, UUID> {
    // findById/existsById/deleteById bawaan JpaRepository sudah cukup di sini,
    // karena id-nya = seller_id itu sendiri (shared PK).
}

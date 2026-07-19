package com.example.kopling_be.repository;

import com.example.kopling_be.entity.OtpVerification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface OtpVerificationRepository extends JpaRepository<OtpVerification, UUID> {
    Page<OtpVerification> findByEmail(String email, Pageable pageable);
    Optional<OtpVerification> findTopByEmailOrderByCreatedAtDesc(String email);
}

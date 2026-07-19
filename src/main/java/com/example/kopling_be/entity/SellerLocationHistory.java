package com.example.kopling_be.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Entity
@Table(name = "seller_location_history")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SellerLocationHistory {

    // Beda dari konvensi UUID biasa: kolom id di DB ini bigint (SERIAL/IDENTITY),
    // jadi ikut schema asli, bukan @GeneratedValue(strategy = GenerationType.UUID).
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "seller_id", nullable = false)
    private SellerProfile seller;

    @Column(nullable = false, precision = 9, scale = 6)
    private BigDecimal latitude;

    @Column(nullable = false, precision = 9, scale = 6)
    private BigDecimal longitude;

    // Tabel ini cuma punya recorded_at (setara created_at, tidak ada updated_at
    // -- log posisi historis, secara alami immutable).
    @Column(name = "recorded_at", nullable = false, updatable = false)
    private OffsetDateTime recordedAt;

    @PrePersist
    protected void onCreate() {
        if (this.recordedAt == null) this.recordedAt = OffsetDateTime.now();
    }
}

package com.example.kopling_be.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * Tabel ini nggak punya kolom id sendiri -- PK-nya seller_id (1-1 sharing PK
 * dengan seller_profiles), jadi dipetakan pakai @MapsId, bukan @GeneratedValue biasa.
 */
@Entity
@Table(name = "seller_locations")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SellerLocation {

    @Id
    @Column(name = "seller_id")
    private UUID sellerId;

    @OneToOne(fetch = FetchType.LAZY)
    @MapsId
    @JoinColumn(name = "seller_id")
    private SellerProfile seller;

    @Column(nullable = false, precision = 9, scale = 6)
    private BigDecimal latitude;

    @Column(nullable = false, precision = 9, scale = 6)
    private BigDecimal longitude;

    // Tabel ini cuma punya updated_at (tidak ada created_at terpisah); updated_at
    // juga yang diisi pas insert pertama kali.
    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        this.updatedAt = OffsetDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = OffsetDateTime.now();
    }
}

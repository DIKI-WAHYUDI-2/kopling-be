package com.example.kopling_be.repository;

import com.example.kopling_be.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface ProductRepository extends JpaRepository<Product, UUID> {
    Page<Product> findBySellerId(UUID sellerId, Pageable pageable);

    /**
     * Harga termurah dari produk AKTIF, per seller, buat sekumpulan sellerId
     * sekaligus (dipakai di halaman Explore) -- supaya nggak query satu-satu
     * per seller (N+1).
     * Tiap Object[] hasilnya: [0] = UUID sellerId, [1] = BigDecimal minPrice.
     */
    @Query("SELECT p.seller.id, MIN(p.price) FROM Product p " +
            "WHERE p.isAvailable = true AND p.seller.id IN :sellerIds " +
            "GROUP BY p.seller.id")
    List<Object[]> findMinPriceBySellerIds(@Param("sellerIds") List<UUID> sellerIds);
}

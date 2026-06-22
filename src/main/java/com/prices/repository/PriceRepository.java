package com.prices.repository;

import com.prices.model.Price;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface PriceRepository extends JpaRepository<Price, Long> {

    @Query("SELECT p FROM Price p WHERE p.brandId = :brandId AND p.productId = :productId AND :date BETWEEN p.startDate AND p.endDate")
    List<Price> findApplicablePrices(
            @Param("brandId") Integer brandId,
            @Param("productId") Integer productId,
            @Param("date") LocalDateTime date
    );
}

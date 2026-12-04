package com.itcpc.spices.pricing.repository;

import com.itcpc.spices.pricing.entity.PriceEntry;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface PriceEntryRepository extends JpaRepository<PriceEntry, Long> {
    boolean existsByPriceDate(LocalDate priceDate);
    Optional<PriceEntry> findByPriceDate(LocalDate priceDate);
    List<PriceEntry> findByPriceDateBetweenOrderByPriceDateAsc(LocalDate from, LocalDate to);
    Optional<PriceEntry> findFirstByOrderByPriceDateDesc();
}

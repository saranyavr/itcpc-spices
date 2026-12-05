package com.itcpc.spices.inventory.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.itcpc.spices.inventory.entity.StockMovement;

public interface StockMovementRepository
        extends JpaRepository<StockMovement, Long> {

}
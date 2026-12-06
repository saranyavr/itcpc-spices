package com.itcpc.spices.inventory.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.itcpc.spices.inventory.entity.InventoryLot;

public interface InventoryLotRepository
        extends JpaRepository<InventoryLot, Long> {

}
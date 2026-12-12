package com.itcpc.spices.inventory.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.itcpc.spices.inventory.entity.InventoryLot;

@Repository("stockInventoryLotRepository")
public interface InventoryLotRepository
        extends JpaRepository<InventoryLot, Long> {

}
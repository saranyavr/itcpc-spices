
package com.itcpc.spices.inventory.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.itcpc.spices.inventory.entity.InventoryLot;
import com.itcpc.spices.inventory.repository.InventoryLotRepository;

@Service
public class InventoryServiceImpl implements InventoryService {

    private final InventoryLotRepository inventoryLotRepository;

    public InventoryServiceImpl(InventoryLotRepository inventoryLotRepository) {
        this.inventoryLotRepository = inventoryLotRepository;
    }

    @Override
    public InventoryLot addInventory(InventoryLot inventoryLot) {
        return inventoryLotRepository.save(inventoryLot);
    }

    @Override
    public List<InventoryLot> getAllInventory() {
        return inventoryLotRepository.findAll();
    }

    @Override
    public InventoryLot getInventoryById(Long lotId) {
        return inventoryLotRepository.findById(lotId)
                .orElseThrow(() -> new RuntimeException("Inventory lot not found"));
    }

    @Override
    public InventoryLot updateInventory(Long lotId, InventoryLot inventoryLot) {

        InventoryLot existingInventory = getInventoryById(lotId);

        existingInventory.setProductName(inventoryLot.getProductName());
        existingInventory.setGrade(inventoryLot.getGrade());
        existingInventory.setTotalQuantity(inventoryLot.getTotalQuantity());
        existingInventory.setAvailableQuantity(inventoryLot.getAvailableQuantity());
        existingInventory.setWarehouseLocation(inventoryLot.getWarehouseLocation());

        return inventoryLotRepository.save(existingInventory);
    }

    @Override
    public void deleteInventory(Long lotId) {
        InventoryLot existingInventory = getInventoryById(lotId);
        inventoryLotRepository.delete(existingInventory);
    }
}

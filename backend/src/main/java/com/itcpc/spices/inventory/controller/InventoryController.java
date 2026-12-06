
package com.itcpc.spices.inventory.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.itcpc.spices.inventory.entity.InventoryLot;
import com.itcpc.spices.inventory.service.InventoryService;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {

    private final InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService) {

        this.inventoryService = inventoryService;
    }

    // Add inventory
    @PostMapping
    public ResponseEntity<InventoryLot> addInventory(
            @RequestBody InventoryLot inventoryLot) {

        return new ResponseEntity<>(
                inventoryService.addInventory(inventoryLot),
                HttpStatus.CREATED);
    }

    // Get all inventory
    @GetMapping
    public ResponseEntity<List<InventoryLot>> getAllInventory() {

        return ResponseEntity.ok(inventoryService.getAllInventory());
    }

    // Get inventory by ID
    @GetMapping("/{lotId}")
    public ResponseEntity<InventoryLot> getInventoryById(
            @PathVariable Long lotId) {

        return ResponseEntity.ok(
                inventoryService.getInventoryById(lotId));
    }

    // Update inventory
    @PutMapping("/{lotId}")
    public ResponseEntity<InventoryLot> updateInventory(
            @PathVariable Long lotId,
            @RequestBody InventoryLot inventoryLot) {

        return ResponseEntity.ok(
                inventoryService.updateInventory(lotId, inventoryLot));
    }

    // Delete inventory
    @DeleteMapping("/{lotId}")
    public ResponseEntity<Void> deleteInventory(
            @PathVariable Long lotId) {

        inventoryService.deleteInventory(lotId);
        return ResponseEntity.noContent().build();
    }
}

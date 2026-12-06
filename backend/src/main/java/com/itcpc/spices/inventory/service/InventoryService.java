
package com.itcpc.spices.inventory.service;

import com.itcpc.spices.inventory.entity.InventoryLot;
import java.util.List;

public interface InventoryService {

    InventoryLot addInventory(InventoryLot inventoryLot);

    List<InventoryLot> getAllInventory();

    InventoryLot getInventoryById(Long lotId);

    InventoryLot updateInventory(Long lotId, InventoryLot inventoryLot);

    void deleteInventory(Long lotId);
}

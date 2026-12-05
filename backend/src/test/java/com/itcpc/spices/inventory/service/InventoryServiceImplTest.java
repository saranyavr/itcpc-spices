package com.itcpc.spices.inventory.service;

import com.itcpc.spices.inventory.entity.InventoryLot;
import com.itcpc.spices.inventory.repository.InventoryLotRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class InventoryServiceImplTest {

    @Mock
    private InventoryLotRepository inventoryLotRepository;

    @InjectMocks
    private InventoryServiceImpl inventoryService;

    @Test
    void addInventorySavesAndReturnsLot() {
        InventoryLot lot = createLot();
        when(inventoryLotRepository.save(lot)).thenReturn(lot);

        InventoryLot result = inventoryService.addInventory(lot);

        assertSame(lot, result);
        verify(inventoryLotRepository).save(lot);
    }

    @Test
    void getAllInventoryReturnsAllLots() {
        List<InventoryLot> lots = List.of(createLot(), createLot());
        when(inventoryLotRepository.findAll()).thenReturn(lots);

        List<InventoryLot> result = inventoryService.getAllInventory();

        assertSame(lots, result);
        verify(inventoryLotRepository).findAll();
    }

    @Test
    void getInventoryByIdReturnsMatchingLot() {
        InventoryLot lot = createLot();
        when(inventoryLotRepository.findById(1L)).thenReturn(Optional.of(lot));

        assertSame(lot, inventoryService.getInventoryById(1L));
        verify(inventoryLotRepository).findById(1L);
    }

    @Test
    void getInventoryByIdThrowsWhenLotDoesNotExist() {
        when(inventoryLotRepository.findById(99L)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> inventoryService.getInventoryById(99L)
        );

        assertEquals("Inventory lot not found", exception.getMessage());
    }

    @Test
    void updateInventoryCopiesEditableFieldsAndSavesExistingLot() {
        InventoryLot existingLot = createLot();
        InventoryLot updates = new InventoryLot();
        updates.setProductName("Cardamom");
        updates.setGrade("A");
        updates.setTotalQuantity(new BigDecimal("50.000"));
        updates.setAvailableQuantity(new BigDecimal("45.000"));
        updates.setWarehouseLocation("Warehouse B");
        when(inventoryLotRepository.findById(1L)).thenReturn(Optional.of(existingLot));
        when(inventoryLotRepository.save(existingLot)).thenReturn(existingLot);

        InventoryLot result = inventoryService.updateInventory(1L, updates);

        assertSame(existingLot, result);
        assertEquals("Cardamom", existingLot.getProductName());
        assertEquals("A", existingLot.getGrade());
        assertEquals(new BigDecimal("50.000"), existingLot.getTotalQuantity());
        assertEquals(new BigDecimal("45.000"), existingLot.getAvailableQuantity());
        assertEquals("Warehouse B", existingLot.getWarehouseLocation());
        verify(inventoryLotRepository).save(existingLot);
    }

    @Test
    void updateInventoryDoesNotSaveWhenLotDoesNotExist() {
        when(inventoryLotRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(
                RuntimeException.class,
                () -> inventoryService.updateInventory(99L, createLot())
        );

        verify(inventoryLotRepository, never()).save(any(InventoryLot.class));
    }

    @Test
    void deleteInventoryDeletesExistingLot() {
        InventoryLot lot = createLot();
        when(inventoryLotRepository.findById(1L)).thenReturn(Optional.of(lot));

        inventoryService.deleteInventory(1L);

        verify(inventoryLotRepository).delete(lot);
    }

    @Test
    void deleteInventoryDoesNotDeleteWhenLotDoesNotExist() {
        when(inventoryLotRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> inventoryService.deleteInventory(99L));

        verify(inventoryLotRepository, never()).delete(any(InventoryLot.class));
    }

    private InventoryLot createLot() {
        InventoryLot lot = new InventoryLot();
        lot.setLotId(1L);
        lot.setProductName("Pepper");
        lot.setGrade("B");
        lot.setTotalQuantity(new BigDecimal("100.000"));
        lot.setAvailableQuantity(new BigDecimal("90.000"));
        lot.setWarehouseLocation("Warehouse A");
        return lot;
    }
}

package com.itcpc.spices.inventory.controller;

import com.itcpc.spices.inventory.entity.InventoryLot;
import com.itcpc.spices.inventory.service.InventoryService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class InventoryControllerTest {

    @Mock
    private InventoryService inventoryService;

    @InjectMocks
    private InventoryController inventoryController;

    @Test
    void addInventoryReturnsCreatedWithSavedLot() {
        InventoryLot lot = new InventoryLot();
        when(inventoryService.addInventory(lot)).thenReturn(lot);

        var response = inventoryController.addInventory(lot);

        assertEquals(201, response.getStatusCode().value());
        assertSame(lot, response.getBody());
        verify(inventoryService).addInventory(lot);
    }

    @Test
    void getAllInventoryReturnsOkWithLots() {
        List<InventoryLot> lots = List.of(new InventoryLot());
        when(inventoryService.getAllInventory()).thenReturn(lots);

        var response = inventoryController.getAllInventory();

        assertEquals(200, response.getStatusCode().value());
        assertSame(lots, response.getBody());
        verify(inventoryService).getAllInventory();
    }

    @Test
    void getInventoryByIdReturnsOkWithMatchingLot() {
        InventoryLot lot = new InventoryLot();
        when(inventoryService.getInventoryById(1L)).thenReturn(lot);

        var response = inventoryController.getInventoryById(1L);

        assertEquals(200, response.getStatusCode().value());
        assertSame(lot, response.getBody());
        verify(inventoryService).getInventoryById(1L);
    }

    @Test
    void updateInventoryReturnsOkWithUpdatedLot() {
        InventoryLot lot = new InventoryLot();
        when(inventoryService.updateInventory(1L, lot)).thenReturn(lot);

        var response = inventoryController.updateInventory(1L, lot);

        assertEquals(200, response.getStatusCode().value());
        assertSame(lot, response.getBody());
        verify(inventoryService).updateInventory(1L, lot);
    }

    @Test
    void deleteInventoryReturnsNoContent() {
        var response = inventoryController.deleteInventory(1L);

        assertEquals(204, response.getStatusCode().value());
        verify(inventoryService).deleteInventory(1L);
    }
}

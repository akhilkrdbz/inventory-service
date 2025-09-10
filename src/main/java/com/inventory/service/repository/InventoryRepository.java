package com.inventory.service.repository;

import com.inventory.service.entity.Inventory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface InventoryRepository extends JpaRepository<Inventory, String> {

    @Query("""
        SELECT i
        FROM Inventory i
        WHERE i.itemId = :itemId AND i.inventoryId = :inventoryId
    """)
    Optional<Inventory> findByItemAndInventory(String itemId, String inventoryId);

    @Query("""
        SELECT COALESCE(SUM(i.availableQty - COALESCE(l.qty,0)),0)
        FROM Inventory i
        LEFT JOIN InventoryLock l
          ON i.itemId = l.itemId AND i.inventoryId = l.inventoryId AND l.expiresAt > CURRENT_TIMESTAMP
        WHERE i.itemId = :itemId AND i.inventoryId = :inventoryId
    """)
    Integer getEffectiveStock(@Param("itemId") String itemId, @Param("inventoryId") String inventoryId);
}


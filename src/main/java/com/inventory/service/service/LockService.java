package com.inventory.service.service;

import com.inventory.service.entity.Inventory;
import com.inventory.service.entity.InventoryLock;
import com.inventory.service.repository.InventoryLockRepository;
import com.inventory.service.repository.InventoryRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@Slf4j
public class LockService {

    private final InventoryRepository inventoryRepo;
    private final InventoryLockRepository lockRepo;

    public LockService(InventoryRepository inventoryRepo,
                       InventoryLockRepository lockRepo) {
        this.inventoryRepo = inventoryRepo;
        this.lockRepo = lockRepo;
    }

    @Transactional
    public UUID createLock(String inventoryId, String sku, int qty, int ttlSeconds) {
        Inventory inv = inventoryRepo.findByItemAndInventory(sku, inventoryId)
                .orElseThrow(() -> new IllegalArgumentException("Sku %s not found under inventory %s for create lock".formatted(sku, inventoryId)));

        if (inv.getAvailableQty() < qty) throw new IllegalStateException("Insufficient stock");

        inv.setAvailableQty(inv.getAvailableQty() - qty);
        inventoryRepo.save(inv);

        InventoryLock lock = new InventoryLock();
        lock.setLockId(UUID.randomUUID());
        lock.setItemId(sku);
        lock.setInventoryId(inventoryId);
        lock.setQty(qty);
        lock.setCreatedAt(Instant.now());
        lock.setExpiresAt(Instant.now().plusSeconds(ttlSeconds));

        lockRepo.save(lock);

        return lock.getLockId();
    }

    @Transactional
    public void releaseLock(UUID lockId) {
        lockRepo.findById(lockId).ifPresent(lock -> {
            Inventory inv = inventoryRepo.findByItemAndInventory(lock.getItemId(), lock.getInventoryId())
                    .orElseThrow(() -> new IllegalArgumentException("Sku %s not found under inventory %s for create lock".formatted(lock.getItemId(), lock.getInventoryId())));

            inv.setAvailableQty(inv.getAvailableQty() + lock.getQty());
            inventoryRepo.save(inv);
            lockRepo.delete(lock);
        });
    }

    /**
     * Cleanup the expired locks with in every 1 minutes
     */
    @Scheduled(fixedRate = 60_000)
    @Transactional
    public void cleanupExpiredLocks() {
        List<InventoryLock> expired = lockRepo.findByExpiresAtBefore(Instant.now());
        for (InventoryLock lock : expired) {
            try {
                releaseLock(lock.getLockId());
            } catch (Exception e) {
                log.error("Error while releasing the lock for lock id {}", lock.getLockId(), e);
            }
        }
    }


}

package com.inventory.service.repository;

import com.inventory.service.entity.InventoryLock;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface InventoryLockRepository extends JpaRepository<InventoryLock, UUID> {
    List<InventoryLock> findByExpiresAtBefore(Instant cutoff);
}

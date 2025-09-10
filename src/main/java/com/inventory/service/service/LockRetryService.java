package com.inventory.service.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@Slf4j
public class LockRetryService {

    private final LockService lockService;

    public LockRetryService(LockService lockService) {
        this.lockService = lockService;
    }

    public UUID tryCreateLock(String inventoryId, String sku, int qty, int ttlSeconds) {
        int retries = 3;
        while (retries-- > 0) {
            try {
                return lockService.createLock(inventoryId, sku, qty, ttlSeconds);
            } catch (ObjectOptimisticLockingFailureException e) {
                log.error("Exception while creating the lock, Retrying attempt {}", retries, e.getCause());
                if (retries == 0) throw e;
                try { Thread.sleep(50); } catch (InterruptedException ignored) {}
            }
        }
        throw new IllegalStateException("Could not acquire lock after retries");
    }

    public void releaseLock(UUID lockId) {
        lockService.releaseLock(lockId);
    }
}


package com.inventory.service.controller;

import com.inventory.service.service.LockRetryService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/locks")
public class LockController {

    private final LockRetryService lockRetryService;

    public LockController(LockRetryService lockRetryService) {
        this.lockRetryService = lockRetryService;
    }

    @PostMapping
    public ResponseEntity<UUID> lock(@RequestParam String inventoryId,
                                     @RequestParam String sku,
                                     @RequestParam int qty,
                                     @RequestParam(defaultValue = "120") int ttl) {
        return ResponseEntity.ok(lockRetryService.tryCreateLock(inventoryId, sku, qty, ttl));
    }

    @DeleteMapping("/{lockId}")
    public ResponseEntity<Object> release(@PathVariable UUID lockId) {
        lockRetryService.releaseLock(lockId);
        return ResponseEntity.noContent().build();
    }
}


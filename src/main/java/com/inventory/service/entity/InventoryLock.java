package com.inventory.service.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "inventory_lock")
@Getter
@Setter
public class InventoryLock {
    @Id
    private UUID lockId;

    private String itemId;
    private String inventoryId;
    private int qty;
    private Instant createdAt;
    private Instant expiresAt;
}

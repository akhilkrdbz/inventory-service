package com.inventory.service.entity;

import com.ibm.db2.cmx.annotation.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "inventory")
@Getter
@Setter
public class Inventory {
    @Id
    @Column(name = "item_id")
    private String itemId;

    @Id
    @Column(name = "inventory_id")
    private String inventoryId;

    private int availableQty;

    @Version
    private int version;
}


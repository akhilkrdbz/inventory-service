package com.inventory.service.service;

import com.inventory.service.dto.AvailabilityDto;
import com.inventory.service.dto.AvailabilityRequest;
import com.inventory.service.repository.InventoryRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class StockService {

    private final InventoryRepository inventoryRepo;

    public StockService(InventoryRepository inventoryRepo) {
        this.inventoryRepo = inventoryRepo;
    }

    public List<AvailabilityDto> checkAvailability(List<AvailabilityRequest> requests) {

        List<AvailabilityDto> result = new ArrayList<>();

        for (AvailabilityRequest req : requests) {
            for (String inventoryId : req.inventories()) {
                int effectiveStock = inventoryRepo.getEffectiveStock(req.sku(), inventoryId);
                boolean available = effectiveStock >= req.qty();

                result.add(new AvailabilityDto(req.sku(), inventoryId, available));
            }
        }

        return result;
    }
}


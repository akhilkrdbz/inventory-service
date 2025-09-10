package com.inventory.service.dto;

import java.util.List;

public record AvailabilityRequest(String sku, int qty, List<String> inventories) {}

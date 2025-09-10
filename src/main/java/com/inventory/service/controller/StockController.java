package com.inventory.service.controller;

import com.inventory.service.dto.AvailabilityDto;
import com.inventory.service.dto.AvailabilityRequest;
import com.inventory.service.service.StockService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/availability")
public class StockController {

    private final StockService stockService;

    public StockController(StockService stockService) {
        this.stockService = stockService;
    }

    @PostMapping
    public ResponseEntity<List<AvailabilityDto>> check(@RequestBody List<AvailabilityRequest> requests) {
        return ResponseEntity.ok(stockService.checkAvailability(requests));
    }
}


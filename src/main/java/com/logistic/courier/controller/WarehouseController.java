package com.logistic.courier.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.logistic.courier.entity.Warehouse;
import com.logistic.courier.service.WarehouseService;
import com.logistic.courier.util.ResponseStructure;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/warehouses")
@RequiredArgsConstructor
public class WarehouseController {

    private final WarehouseService warehouseService;

    @PostMapping
    public ResponseEntity<ResponseStructure<Warehouse>> create(
            @Valid @RequestBody Warehouse warehouse) {

        return warehouseService.create(warehouse);
    }

    @GetMapping
    public ResponseEntity<ResponseStructure<List<Warehouse>>> findAll(
            @RequestParam(required = false) String location,
            @RequestParam(required = false) Integer capacity) {

        return warehouseService.search(location, capacity);
    }

    @GetMapping("/{warehouseId}")
    public ResponseEntity<ResponseStructure<Warehouse>> findById(
            @PathVariable Integer warehouseId) {

        return warehouseService.findById(warehouseId);
    }

    @PatchMapping("/{warehouseId}")
    public ResponseEntity<ResponseStructure<Warehouse>> update(
            @PathVariable Integer warehouseId,
            @RequestBody Warehouse warehouse) {

        return warehouseService.update(warehouseId, warehouse);
    }

    @DeleteMapping("/{warehouseId}")
    public ResponseEntity<ResponseStructure<String>> delete(@PathVariable Integer warehouseId) {
        return warehouseService.delete(warehouseId);
    }
}

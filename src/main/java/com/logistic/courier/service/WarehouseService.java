package com.logistic.courier.service;

import java.net.URI;
import java.util.List;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.logistic.courier.entity.Warehouse;
import com.logistic.courier.exception.DuplicateResourceException;
import com.logistic.courier.exception.InvalidInputException;
import com.logistic.courier.exception.ResourceInUseException;
import com.logistic.courier.exception.ResourceNotFoundException;
import com.logistic.courier.repository.ShipmentRepository;
import com.logistic.courier.repository.WarehouseRepository;
import com.logistic.courier.util.ResponseStructure;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class WarehouseService {

    private final WarehouseRepository warehouseRepository;
    private final ShipmentRepository shipmentRepository;
    private final Validator validator;

    @Transactional
    public ResponseEntity<ResponseStructure<Warehouse>> create(Warehouse warehouse) {
        if (warehouseRepository.existsByWarehousePhoneNumber(warehouse.getWarehousePhoneNumber())) {
            throw new DuplicateResourceException("Warehouse phone number is already in use.");
        }

        warehouse.setWarehouseId(null);
        Warehouse saved = warehouseRepository.saveAndFlush(warehouse);

        return ResponseEntity
                .created(URI.create("/api/warehouses/" + saved.getWarehouseId()))
                .body(new ResponseStructure<>(HttpStatus.CREATED.value(),
                        "Warehouse created successfully.", saved));
    }

    @Transactional(readOnly = true)
    public ResponseEntity<ResponseStructure<List<Warehouse>>> findAll() {
        return ok("Warehouses retrieved successfully.", warehouseRepository.findAll());
    }

    @Transactional(readOnly = true)
    public ResponseEntity<ResponseStructure<Warehouse>> findById(Integer warehouseId) {
        return ok("Warehouse retrieved successfully.", getWarehouse(warehouseId));
    }

    @Transactional(readOnly = true)
    public ResponseEntity<ResponseStructure<List<Warehouse>>> search(
            String location, Integer capacity) {

        if (location != null && capacity != null) {
            throw new InvalidInputException(
                    "Provide either location or capacity as a filter, not both.");
        }

        List<Warehouse> warehouses;
        if (location != null) {
            warehouses = warehouseRepository.findByWarehouseLocationIgnoreCase(location);
        } else if (capacity != null) {
            warehouses = warehouseRepository.findByCapacityGreaterThan(capacity);
        } else {
            warehouses = warehouseRepository.findAll();
        }

        return ok("Warehouses retrieved successfully.", warehouses);
    }

    /**
     * Partial update: only the fields present in the request body are copied.
     */
    @Transactional
    public ResponseEntity<ResponseStructure<Warehouse>> update(
            Integer warehouseId, Warehouse request) {

        Warehouse warehouse = getWarehouse(warehouseId);

        if (request.getWarehouseName() != null) {
            warehouse.setWarehouseName(request.getWarehouseName());
        }
        if (request.getWarehouseLocation() != null) {
            warehouse.setWarehouseLocation(request.getWarehouseLocation());
        }
        if (request.getCapacity() != null) {
            warehouse.setCapacity(request.getCapacity());
        }
        if (request.getWarehousePhoneNumber() != null
                && !request.getWarehousePhoneNumber().equals(warehouse.getWarehousePhoneNumber())) {
            if (warehouseRepository.existsByWarehousePhoneNumberAndWarehouseIdNot(
                    request.getWarehousePhoneNumber(), warehouseId)) {
                throw new DuplicateResourceException("Warehouse phone number is already in use.");
            }
            warehouse.setWarehousePhoneNumber(request.getWarehousePhoneNumber());
        }

        validate(warehouse);
        Warehouse updated = warehouseRepository.saveAndFlush(warehouse);
        return ok("Warehouse updated successfully.", updated);
    }

    @Transactional
    public ResponseEntity<ResponseStructure<String>> delete(Integer warehouseId) {
        Warehouse warehouse = getWarehouse(warehouseId);
        if (shipmentRepository.existsByWarehouseWarehouseId(warehouseId)) {
            throw new ResourceInUseException(
                    "Warehouse cannot be deleted because shipments are assigned to it.");
        }
        warehouseRepository.delete(warehouse);
        return ok("Warehouse deleted successfully.", "Warehouse deleted successfully");
    }

    private Warehouse getWarehouse(Integer warehouseId) {
        return warehouseRepository.findById(warehouseId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Warehouse not found with id: " + warehouseId));
    }

    private void validate(Warehouse warehouse) {
        Set<ConstraintViolation<Warehouse>> violations = validator.validate(warehouse);
        if (!violations.isEmpty()) {
            throw new InvalidInputException(violations.iterator().next().getMessage());
        }
    }

    private <T> ResponseEntity<ResponseStructure<T>> ok(String message, T data) {
        return ResponseEntity.ok(new ResponseStructure<>(HttpStatus.OK.value(), message, data));
    }
}

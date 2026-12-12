package com.logistic.courier.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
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

import com.logistic.courier.entity.DeliveryAgent;
import com.logistic.courier.entity.Shipment;
import com.logistic.courier.entity.ShipmentStatus;
import com.logistic.courier.entity.TrackingHistory;
import com.logistic.courier.entity.Warehouse;
import com.logistic.courier.service.ShipmentService;
import com.logistic.courier.service.TrackingHistoryService;
import com.logistic.courier.util.ResponseStructure;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/shipments")
@RequiredArgsConstructor
public class ShipmentController {

    private final ShipmentService shipmentService;
    private final TrackingHistoryService trackingHistoryService;

    @PostMapping
    public ResponseEntity<ResponseStructure<Shipment>> create(@Valid @RequestBody Shipment shipment) {
        return shipmentService.create(shipment);
    }

    @GetMapping
    public ResponseEntity<ResponseStructure<List<Shipment>>> findAll() {
        return shipmentService.findAll();
    }

    @GetMapping("/{shipmentId}")
    public ResponseEntity<ResponseStructure<Shipment>> findById(@PathVariable Integer shipmentId) {
        return shipmentService.findById(shipmentId);
    }

    @GetMapping("/tracking/{trackingNumber}")
    public ResponseEntity<ResponseStructure<Shipment>> findByTrackingNumber(@PathVariable String trackingNumber) {
        return shipmentService.findByTrackingNumber(trackingNumber);
    }

    @GetMapping("/customer/{customerId}")
    public ResponseEntity<ResponseStructure<List<Shipment>>> findByCustomer(@PathVariable Integer customerId) {
        return shipmentService.findByCustomer(customerId);
    }

    @GetMapping("/warehouse/{warehouseId}")
    public ResponseEntity<ResponseStructure<List<Shipment>>> findByWarehouse(@PathVariable Integer warehouseId) {
        return shipmentService.findByWarehouse(warehouseId);
    }

    @GetMapping("/delivery-agent/{deliveryAgentId}")
    public ResponseEntity<ResponseStructure<List<Shipment>>> findByDeliveryAgent(@PathVariable Integer deliveryAgentId) {
        return shipmentService.findByDeliveryAgent(deliveryAgentId);
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<ResponseStructure<List<Shipment>>> findByStatus(@PathVariable ShipmentStatus status) {
        return shipmentService.findByStatus(status);
    }

    @GetMapping("/route")
    public ResponseEntity<ResponseStructure<List<Shipment>>> findByRoute(@RequestParam String source,@RequestParam String destination) {
        return shipmentService.findByRoute(source, destination);
    }

    @GetMapping("/delivery-date/{deliveryDate}")
    public ResponseEntity<ResponseStructure<List<Shipment>>> findByDeliveryDate(@PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate deliveryDate) {
        return shipmentService.findByDeliveryDate(deliveryDate);
    }

    @PatchMapping("/{shipmentId}/status")
    public ResponseEntity<ResponseStructure<Shipment>> updateStatus(@PathVariable Integer shipmentId,@RequestBody Shipment request) {
        return shipmentService.updateStatus(shipmentId, request.getStatus());
    }

    @PatchMapping("/{shipmentId}/delivery-agent")
    public ResponseEntity<ResponseStructure<Shipment>> assignDeliveryAgent(@PathVariable Integer shipmentId,@RequestBody DeliveryAgent request) {
        return shipmentService.assignDeliveryAgent(shipmentId, request.getDeliveryId());
    }

    @PatchMapping("/{shipmentId}/warehouse")
    public ResponseEntity<ResponseStructure<Shipment>> assignWarehouse(@PathVariable Integer shipmentId,@RequestBody Warehouse request) {
        return shipmentService.assignWarehouse(shipmentId, request.getWarehouseId());
    }

    @GetMapping("/{shipmentId}/tracking-history")
    public ResponseEntity<ResponseStructure<List<TrackingHistory>>> findTrackingHistory(@PathVariable Integer shipmentId) {
        return trackingHistoryService.findByShipmentId(shipmentId);
    }

    @PostMapping("/{shipmentId}/tracking-history")
    public ResponseEntity<ResponseStructure<TrackingHistory>> addTrackingHistory(@PathVariable Integer shipmentId,@Valid @RequestBody TrackingHistory history) {
        return trackingHistoryService.create(shipmentId, history);
    }

    @DeleteMapping("/{shipmentId}")
    public ResponseEntity<ResponseStructure<String>> delete(@PathVariable Integer shipmentId) {
        return shipmentService.delete(shipmentId);
    }
}

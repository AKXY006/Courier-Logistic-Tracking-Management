package com.logistic.courier.controller;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.logistic.courier.entity.DeliveryAgent;
import com.logistic.courier.service.DeliveryAgentService;
import com.logistic.courier.util.ResponseStructure;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/delivery-agents")
@RequiredArgsConstructor
public class DeliveryAgentController {

    private final DeliveryAgentService deliveryAgentService;

    @PostMapping
    public ResponseEntity<ResponseStructure<DeliveryAgent>> create( @Valid @RequestBody DeliveryAgent agent) {
        return deliveryAgentService.create(agent);
    }

    @GetMapping
    public ResponseEntity<ResponseStructure<List<DeliveryAgent>>> findAll() {
        return deliveryAgentService.findAll();
    }

    @GetMapping("/{deliveryId}")
    public ResponseEntity<ResponseStructure<DeliveryAgent>> findById(@PathVariable Integer deliveryId) {
        return deliveryAgentService.findById(deliveryId);
    }

    @GetMapping("/by-phone/{phoneNumber}")
    public ResponseEntity<ResponseStructure<DeliveryAgent>> findByPhoneNumber(@PathVariable String phoneNumber) {
        return deliveryAgentService.findByPhoneNumber(phoneNumber);
    }

    @GetMapping("/by-vehicle/{vehicleNumber}")
    public ResponseEntity<ResponseStructure<DeliveryAgent>> findByVehicleNumber(@PathVariable String vehicleNumber) {
        return deliveryAgentService.findByVehicleNumber(vehicleNumber);
    }

    @GetMapping("/by-rating/{rating}")
    public ResponseEntity<ResponseStructure<List<DeliveryAgent>>> findByRating(@PathVariable BigDecimal rating) {
        return deliveryAgentService.findByRating(rating);
    }

    @PatchMapping("/{deliveryId}")
    public ResponseEntity<ResponseStructure<DeliveryAgent>> update( @PathVariable Integer deliveryId,@RequestBody DeliveryAgent agent) {
        return deliveryAgentService.update(deliveryId, agent);
    }

    @DeleteMapping("/{deliveryId}")
    public ResponseEntity<ResponseStructure<String>> delete(@PathVariable Integer deliveryId) {
        return deliveryAgentService.delete(deliveryId);
    }
}

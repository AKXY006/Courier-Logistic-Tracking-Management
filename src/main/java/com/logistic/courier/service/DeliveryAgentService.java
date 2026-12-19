package com.logistic.courier.service;

import java.math.BigDecimal;
import java.net.URI;
import java.util.List;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.logistic.courier.entity.DeliveryAgent;
import com.logistic.courier.exception.DuplicateResourceException;
import com.logistic.courier.exception.InvalidInputException;
import com.logistic.courier.exception.ResourceInUseException;
import com.logistic.courier.exception.ResourceNotFoundException;
import com.logistic.courier.repository.DeliveryAgentRepository;
import com.logistic.courier.repository.ShipmentRepository;
import com.logistic.courier.util.ResponseStructure;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class DeliveryAgentService {

    private final DeliveryAgentRepository deliveryAgentRepository;
    private final ShipmentRepository shipmentRepository;
    private final Validator validator;

    @Transactional
    public ResponseEntity<ResponseStructure<DeliveryAgent>> create(DeliveryAgent agent) {
        if (deliveryAgentRepository.existsByPhoneNumber(agent.getPhoneNumber())) {
            throw new DuplicateResourceException("Delivery agent phone number is already in use.");
        }
        if (deliveryAgentRepository.existsByVehicleNumber(agent.getVehicleNumber())) {
            throw new DuplicateResourceException("Delivery agent vehicle number is already in use.");
        }

        agent.setDeliveryId(null);
        DeliveryAgent saved = deliveryAgentRepository.saveAndFlush(agent);

        return ResponseEntity
                .created(URI.create("/api/delivery-agents/" + saved.getDeliveryId()))
                .body(new ResponseStructure<>(HttpStatus.CREATED.value(),
                        "Delivery agent created successfully.", saved));
    }

    @Transactional(readOnly = true)
    public ResponseEntity<ResponseStructure<List<DeliveryAgent>>> findAll() {
        return ok("Delivery agents retrieved successfully.", deliveryAgentRepository.findAll());
    }

    @Transactional(readOnly = true)
    public ResponseEntity<ResponseStructure<DeliveryAgent>> findById(Integer deliveryId) {
        return ok("Delivery agent retrieved successfully.", getAgent(deliveryId));
    }

    @Transactional(readOnly = true)
    public ResponseEntity<ResponseStructure<DeliveryAgent>> findByVehicleNumber(String vehicleNumber) {
        DeliveryAgent agent = deliveryAgentRepository.findByVehicleNumber(vehicleNumber)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Delivery agent not found with vehicle number: " + vehicleNumber));
        return ok("Delivery agent retrieved successfully.", agent);
    }

    @Transactional(readOnly = true)
    public ResponseEntity<ResponseStructure<DeliveryAgent>> findByPhoneNumber(String phoneNumber) {
        DeliveryAgent agent = deliveryAgentRepository.findByPhoneNumber(phoneNumber)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Delivery agent not found with phone number: " + phoneNumber));
        return ok("Delivery agent retrieved successfully.", agent);
    }

    @Transactional(readOnly = true)
    public ResponseEntity<ResponseStructure<List<DeliveryAgent>>> findByRating(BigDecimal rating) {
        return ok("Delivery agents retrieved successfully.",
                deliveryAgentRepository.findByRatingGreaterThan(rating));
    }

    /**
     * Partial update: only the fields present in the request body are copied.
     */
    @Transactional
    public ResponseEntity<ResponseStructure<DeliveryAgent>> update(
            Integer deliveryId, DeliveryAgent request) {

        DeliveryAgent agent = getAgent(deliveryId);

        if (request.getName() != null) {
            agent.setName(request.getName());
        }
        if (request.getPhoneNumber() != null
                && !request.getPhoneNumber().equals(agent.getPhoneNumber())) {
            if (deliveryAgentRepository.existsByPhoneNumberAndDeliveryIdNot(
                    request.getPhoneNumber(), deliveryId)) {
                throw new DuplicateResourceException("Delivery agent phone number is already in use.");
            }
            agent.setPhoneNumber(request.getPhoneNumber());
        }
        if (request.getVehicleNumber() != null
                && !request.getVehicleNumber().equals(agent.getVehicleNumber())) {
            if (deliveryAgentRepository.existsByVehicleNumberAndDeliveryIdNot(
                    request.getVehicleNumber(), deliveryId)) {
                throw new DuplicateResourceException("Delivery agent vehicle number is already in use.");
            }
            agent.setVehicleNumber(request.getVehicleNumber());
        }
        if (request.getAvailable() != null) {
            agent.setAvailable(request.getAvailable());
        }
        if (request.getRating() != null) {
            agent.setRating(request.getRating());
        }

        validate(agent);
        DeliveryAgent updated = deliveryAgentRepository.saveAndFlush(agent);
        return ok("Delivery agent updated successfully.", updated);
    }

    @Transactional
    public ResponseEntity<ResponseStructure<String>> delete(Integer deliveryId) {
        DeliveryAgent agent = getAgent(deliveryId);
        if (shipmentRepository.existsByDeliveryAgentDeliveryId(deliveryId)) {
            throw new ResourceInUseException(
                    "Delivery agent cannot be deleted because shipments are assigned to it.");
        }
        deliveryAgentRepository.delete(agent);
        return ok("Delivery agent deleted successfully.", "Delivery agent deleted successfully");
    }

    private DeliveryAgent getAgent(Integer deliveryId) {
        return deliveryAgentRepository.findById(deliveryId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Delivery agent not found with id: " + deliveryId));
    }

    private void validate(DeliveryAgent agent) {
        Set<ConstraintViolation<DeliveryAgent>> violations = validator.validate(agent);
        if (!violations.isEmpty()) {
            throw new InvalidInputException(violations.iterator().next().getMessage());
        }
    }

    private <T> ResponseEntity<ResponseStructure<T>> ok(String message, T data) {
        return ResponseEntity.ok(new ResponseStructure<>(HttpStatus.OK.value(), message, data));
    }
}

package com.logistic.courier.service;

import java.net.URI;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.logistic.courier.entity.Shipment;
import com.logistic.courier.entity.ShipmentStatus;
import com.logistic.courier.entity.TrackingHistory;
import com.logistic.courier.entity.TrackingStatus;
import com.logistic.courier.exception.InvalidStatusException;
import com.logistic.courier.exception.ResourceNotFoundException;
import com.logistic.courier.repository.ShipmentRepository;
import com.logistic.courier.repository.TrackingHistoryRepository;
import com.logistic.courier.util.ResponseStructure;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TrackingHistoryService {

    private final TrackingHistoryRepository trackingHistoryRepository;
    private final ShipmentRepository shipmentRepository;

    @Transactional(readOnly = true)
    public ResponseEntity<ResponseStructure<List<TrackingHistory>>> findAll() {
        return ok("Tracking history retrieved successfully.", trackingHistoryRepository.findAll());
    }

    @Transactional(readOnly = true)
    public ResponseEntity<ResponseStructure<TrackingHistory>> findById(
            Integer trackingHistoryId) {

        return ok("Tracking history retrieved successfully.", getHistory(trackingHistoryId));
    }

    @Transactional(readOnly = true)
    public ResponseEntity<ResponseStructure<List<TrackingHistory>>> findByStatus(
            TrackingStatus status) {

        return ok("Tracking history retrieved successfully.",
                trackingHistoryRepository.findByTrackingStatus(status));
    }

    @Transactional(readOnly = true)
    public ResponseEntity<ResponseStructure<List<TrackingHistory>>> findByTrackingNumber(
            String trackingNumber) {

        shipmentRepository.findByTrackingNumber(trackingNumber)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Shipment not found with tracking number: " + trackingNumber));
        return ok("Tracking history retrieved successfully.",
                trackingHistoryRepository.findByShipmentTrackingNumber(trackingNumber));
    }

    @Transactional(readOnly = true)
    public ResponseEntity<ResponseStructure<List<TrackingHistory>>> findByShipmentId(
            Integer shipmentId) {

        if (!shipmentRepository.existsById(shipmentId)) {
            throw new ResourceNotFoundException(
                    "Shipment not found with id: " + shipmentId);
        }
        return ok("Tracking history retrieved successfully.",
                trackingHistoryRepository.findByShipmentShipmentId(shipmentId));
    }

    @Transactional
    public ResponseEntity<ResponseStructure<TrackingHistory>> create(
            Integer shipmentId, TrackingHistory history) {

        Shipment shipment = shipmentRepository.findById(shipmentId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Shipment not found with id: " + shipmentId));

        if (shipment.getStatus() == ShipmentStatus.DELIVERED
                || shipment.getStatus() == ShipmentStatus.CANCELLED) {
            throw new InvalidStatusException(
                    "Tracking history cannot be added because shipment is already "
                            + shipment.getStatus() + ".");
        }

        // The database generates the id and the client must not attach another shipment.
        history.setTrackingHistoryId(null);
        shipment.addTrackingHistory(history);

        TrackingHistory saved = trackingHistoryRepository.saveAndFlush(history);
        return ResponseEntity
                .created(URI.create("/api/tracking-history/" + saved.getTrackingHistoryId()))
                .body(new ResponseStructure<>(HttpStatus.CREATED.value(),
                        "Tracking history recorded successfully.", saved));
    }

    private TrackingHistory getHistory(Integer trackingHistoryId) {
        return trackingHistoryRepository.findById(trackingHistoryId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Tracking history not found with id: " + trackingHistoryId));
    }

    private <T> ResponseEntity<ResponseStructure<T>> ok(String message, T data) {
        return ResponseEntity.ok(new ResponseStructure<>(HttpStatus.OK.value(), message, data));
    }
}

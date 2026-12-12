package com.logistic.courier.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.logistic.courier.entity.TrackingHistory;
import com.logistic.courier.entity.TrackingStatus;
import com.logistic.courier.service.TrackingHistoryService;
import com.logistic.courier.util.ResponseStructure;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/tracking-history")
@RequiredArgsConstructor
public class TrackingHistoryController {

    private final TrackingHistoryService trackingHistoryService;

    @GetMapping
    public ResponseEntity<ResponseStructure<List<TrackingHistory>>> findAll() {
        return trackingHistoryService.findAll();
    }

    @GetMapping("/{trackingHistoryId}")
    public ResponseEntity<ResponseStructure<TrackingHistory>> findById(
            @PathVariable Integer trackingHistoryId) {

        return trackingHistoryService.findById(trackingHistoryId);
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<ResponseStructure<List<TrackingHistory>>> findByStatus(
            @PathVariable TrackingStatus status) {

        return trackingHistoryService.findByStatus(status);
    }

    @GetMapping("/tracking/{trackingNumber}")
    public ResponseEntity<ResponseStructure<List<TrackingHistory>>> findByTrackingNumber(
            @PathVariable String trackingNumber) {

        return trackingHistoryService.findByTrackingNumber(trackingNumber);
    }

    @DeleteMapping("/{trackingHistoryId}")
    public ResponseEntity<ResponseStructure<String>> delete(
            @PathVariable Integer trackingHistoryId) {

        return trackingHistoryService.delete(trackingHistoryId);
    }
}

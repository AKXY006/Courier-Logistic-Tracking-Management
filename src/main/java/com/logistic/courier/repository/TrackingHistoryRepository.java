package com.logistic.courier.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.logistic.courier.entity.TrackingHistory;
import com.logistic.courier.entity.TrackingStatus;

@Repository
public interface TrackingHistoryRepository extends JpaRepository<TrackingHistory, Integer> {

    @Override
    @EntityGraph(attributePaths = "shipment")
    Page<TrackingHistory> findAll(Pageable pageable);

    @EntityGraph(attributePaths = "shipment")
    Page<TrackingHistory> findByTrackingStatus(TrackingStatus trackingStatus, Pageable pageable);

    @EntityGraph(attributePaths = "shipment")
    Page<TrackingHistory> findByShipmentTrackingNumber(String trackingNumber, Pageable pageable);

    @EntityGraph(attributePaths = "shipment")
    Page<TrackingHistory> findByShipmentShipmentId(Integer shipmentId, Pageable pageable);
}

package com.logistic.courier.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.logistic.courier.entity.TrackingHistory;
import com.logistic.courier.entity.TrackingStatus;

@Repository
public interface TrackingHistoryRepository extends JpaRepository<TrackingHistory, Integer> {

    List<TrackingHistory> findByTrackingStatus(TrackingStatus trackingStatus);

    List<TrackingHistory> findByShipmentTrackingNumber(String trackingNumber);

    List<TrackingHistory> findByShipmentShipmentId(Integer shipmentId);
}

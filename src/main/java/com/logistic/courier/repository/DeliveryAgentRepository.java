package com.logistic.courier.repository;

import java.math.BigDecimal;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.logistic.courier.entity.DeliveryAgent;

@Repository
public interface DeliveryAgentRepository extends JpaRepository<DeliveryAgent, Integer> {

    Optional<DeliveryAgent> findByVehicleNumber(String vehicleNumber);

    Optional<DeliveryAgent> findByPhoneNumber(String phoneNumber);

    boolean existsByPhoneNumber(String phoneNumber);

    boolean existsByPhoneNumberAndDeliveryIdNot(String phoneNumber, Integer deliveryId);

    boolean existsByVehicleNumber(String vehicleNumber);

    boolean existsByVehicleNumberAndDeliveryIdNot(String vehicleNumber, Integer deliveryId);
 
    Page<DeliveryAgent> findByRatingGreaterThan(BigDecimal rating, Pageable pageable);
}

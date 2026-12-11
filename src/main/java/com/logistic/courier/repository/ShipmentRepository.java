package com.logistic.courier.repository;

import java.time.LocalDate;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.logistic.courier.entity.Shipment;
import com.logistic.courier.entity.ShipmentStatus;

@Repository
public interface ShipmentRepository extends JpaRepository<Shipment, Integer> {

    @Override
    @EntityGraph(attributePaths = {"customer", "warehouse", "deliveryAgent", "payment", "parcel"})
    Optional<Shipment> findById(Integer shipmentId);

    @EntityGraph(attributePaths = {"customer", "warehouse", "deliveryAgent", "payment", "parcel"})
    Optional<Shipment> findByTrackingNumber(String trackingNumber);

    @EntityGraph(attributePaths = {"customer", "warehouse", "deliveryAgent", "payment", "parcel"})
    Optional<Shipment> findByShipmentIdAndCustomerCustomerId(Integer shipmentId, Integer customerId);

    @Override
    @EntityGraph(attributePaths = {"customer", "warehouse", "deliveryAgent", "payment", "parcel"})
    Page<Shipment> findAll(Pageable pageable);

    @EntityGraph(attributePaths = {"customer", "warehouse", "deliveryAgent", "payment", "parcel"})
    Page<Shipment> findByCustomerCustomerId(Integer customerId, Pageable pageable);

    @EntityGraph(attributePaths = {"customer", "warehouse", "deliveryAgent", "payment", "parcel"})
    Page<Shipment> findByWarehouseWarehouseId(Integer warehouseId, Pageable pageable);

    @EntityGraph(attributePaths = {"customer", "warehouse", "deliveryAgent", "payment", "parcel"})
    Page<Shipment> findByDeliveryAgentDeliveryId(Integer deliveryAgentId, Pageable pageable);

    @EntityGraph(attributePaths = {"customer", "warehouse", "deliveryAgent", "payment", "parcel"})
    Page<Shipment> findByStatus(ShipmentStatus status, Pageable pageable);

    @EntityGraph(attributePaths = {"customer", "warehouse", "deliveryAgent", "payment", "parcel"})
    Page<Shipment> findBySourceIgnoreCaseAndDestinationIgnoreCase(
            String source, String destination, Pageable pageable);

    @EntityGraph(attributePaths = {"customer", "warehouse", "deliveryAgent", "payment", "parcel"})
    Page<Shipment> findByDeliveryDate(LocalDate deliveryDate, Pageable pageable);

    boolean existsByTrackingNumber(String trackingNumber);

    boolean existsByCustomerCustomerId(Integer customerId);

    boolean existsByWarehouseWarehouseId(Integer warehouseId);

    boolean existsByDeliveryAgentDeliveryId(Integer deliveryAgentId);

    boolean existsByPaymentPaymentId(Integer paymentId);

    boolean existsByParcelParcelId(Integer parcelId);
}

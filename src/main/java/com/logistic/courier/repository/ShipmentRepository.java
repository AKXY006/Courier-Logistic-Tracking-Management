package com.logistic.courier.repository;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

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

    @Override
    @EntityGraph(attributePaths = {"customer", "warehouse", "deliveryAgent", "payment", "parcel"})
    List<Shipment> findAll();

    @EntityGraph(attributePaths = {"customer", "warehouse", "deliveryAgent", "payment", "parcel"})
    List<Shipment> findByCustomerCustomerId(Integer customerId);

    @EntityGraph(attributePaths = {"customer", "warehouse", "deliveryAgent", "payment", "parcel"})
    List<Shipment> findByWarehouseWarehouseId(Integer warehouseId);

    @EntityGraph(attributePaths = {"customer", "warehouse", "deliveryAgent", "payment", "parcel"})
    List<Shipment> findByDeliveryAgentDeliveryId(Integer deliveryAgentId);

    @EntityGraph(attributePaths = {"customer", "warehouse", "deliveryAgent", "payment", "parcel"})
    List<Shipment> findByStatus(ShipmentStatus status);

    @EntityGraph(attributePaths = {"customer", "warehouse", "deliveryAgent", "payment", "parcel"})
    List<Shipment> findBySourceIgnoreCaseAndDestinationIgnoreCase(
            String source, String destination);

    @EntityGraph(attributePaths = {"customer", "warehouse", "deliveryAgent", "payment", "parcel"})
    List<Shipment> findByDeliveryDate(LocalDate deliveryDate);

    long countByWarehouseWarehouseIdAndStatusIn(
            Integer warehouseId, Collection<ShipmentStatus> statuses);

    boolean existsByTrackingNumber(String trackingNumber);

    boolean existsByCustomerCustomerId(Integer customerId);

    boolean existsByWarehouseWarehouseId(Integer warehouseId);

    boolean existsByDeliveryAgentDeliveryId(Integer deliveryAgentId);

    boolean existsByPaymentPaymentId(Integer paymentId);

    boolean existsByParcelParcelId(Integer parcelId);
}

package com.logistic.courier.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.logistic.courier.entity.Warehouse;

@Repository
public interface WarehouseRepository extends JpaRepository<Warehouse, Integer> {

    Optional<Warehouse> findByWarehousePhoneNumber(String warehousePhoneNumber);

    boolean existsByWarehousePhoneNumber(String warehousePhoneNumber);

    boolean existsByWarehousePhoneNumberAndWarehouseIdNot(String warehousePhoneNumber, Integer warehouseId);

    List<Warehouse> findByWarehouseLocationIgnoreCase(String warehouseLocation);

    List<Warehouse> findByCapacityGreaterThan(Integer capacity);
}

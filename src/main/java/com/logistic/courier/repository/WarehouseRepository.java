package com.logistic.courier.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.logistic.courier.entity.Warehouse;

@Repository
public interface WarehouseRepository extends JpaRepository<Warehouse, Integer> {

    Optional<Warehouse> findByWarehousePhoneNumber(String warehousePhoneNumber);

    boolean existsByWarehousePhoneNumber(String warehousePhoneNumber);

    boolean existsByWarehousePhoneNumberAndWarehouseIdNot(String warehousePhoneNumber, Integer warehouseId);

    Page<Warehouse> findByWarehouseLocationIgnoreCase(String warehouseLocation, Pageable pageable);

    Page<Warehouse> findByCapacityGreaterThan(Integer capacity, Pageable pageable);
}

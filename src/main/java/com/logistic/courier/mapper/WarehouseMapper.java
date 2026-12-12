package com.logistic.courier.mapper;

import com.logistic.courier.dto.WarehouseResponse;
import com.logistic.courier.entity.Warehouse;

public final class WarehouseMapper {

    private WarehouseMapper() {
    }

    public static WarehouseResponse toResponse(Warehouse warehouse) {
        if (warehouse == null) {
            return null;
        }
        return new WarehouseResponse(
                warehouse.getWarehouseId(),
                warehouse.getWarehouseName(),
                warehouse.getWarehouseLocation(),
                warehouse.getCapacity(),
                warehouse.getWarehousePhoneNumber(),
                warehouse.getCreatedAt(),
                warehouse.getUpdatedAt());
    }
}

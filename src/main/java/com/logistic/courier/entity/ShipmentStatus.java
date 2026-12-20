package com.logistic.courier.entity;

import java.util.EnumSet;
import java.util.Set;

public enum ShipmentStatus {

    PENDING,
    PICKED_UP,
    IN_TRANSIT,
    OUT_FOR_DELIVERY,
    DELIVERED,
    CANCELLED;

    // Returns allowed next shipment statuses
    public Set<ShipmentStatus> allowedTransitions() {
        return switch (this) {
            case PENDING -> EnumSet.of(PICKED_UP, CANCELLED);
            case PICKED_UP -> EnumSet.of(IN_TRANSIT, CANCELLED);
            case IN_TRANSIT -> EnumSet.of(OUT_FOR_DELIVERY, CANCELLED);
            case OUT_FOR_DELIVERY -> EnumSet.of(DELIVERED, CANCELLED);
            case DELIVERED, CANCELLED -> EnumSet.noneOf(ShipmentStatus.class);
        };
    }

    // Checks whether the shipment status transition is allowed
    public boolean canTransitionTo(ShipmentStatus target) {
        return allowedTransitions().contains(target);
    }
}

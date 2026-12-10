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

    /**
     * Returns the statuses this status is allowed to move to.
     * Keeping the lifecycle in one place makes invalid transitions explicit and testable.
     */
    public Set<ShipmentStatus> allowedTransitions() {
        return switch (this) {
            case PENDING -> EnumSet.of(PICKED_UP, CANCELLED);
            case PICKED_UP -> EnumSet.of(IN_TRANSIT, CANCELLED);
            case IN_TRANSIT -> EnumSet.of(OUT_FOR_DELIVERY, CANCELLED);
            case OUT_FOR_DELIVERY -> EnumSet.of(DELIVERED, CANCELLED);
            case DELIVERED, CANCELLED -> EnumSet.noneOf(ShipmentStatus.class);
        };
    }

//     public Set<ShipmentStatus> allowedTransitions() {

//     switch (this) {

//         case PENDING:
//             return EnumSet.of(PICKED_UP, CANCELLED);

//         case PICKED_UP:
//             return EnumSet.of(IN_TRANSIT, CANCELLED);

//         case IN_TRANSIT:
//             return EnumSet.of(OUT_FOR_DELIVERY, CANCELLED);

//         case OUT_FOR_DELIVERY:
//             return EnumSet.of(DELIVERED, CANCELLED);

//         case DELIVERED:
//         case CANCELLED:
//             return EnumSet.noneOf(ShipmentStatus.class);

//         default:
//             throw new IllegalStateException("Unexpected status: " + this);
//     }
// }

    public boolean canTransitionTo(ShipmentStatus target) {
        return allowedTransitions().contains(target);
    }
}

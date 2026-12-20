package com.logistic.courier.entity;

import java.util.EnumSet;
import java.util.Set;

public enum PaymentStatus {

    PENDING,
    SUCCESS,
    FAILED,
    REFUNDED;

    // Returns allowed next payment statuses
    public Set<PaymentStatus> allowedTransitions() {
        return switch (this) {
            case PENDING -> EnumSet.of(SUCCESS, FAILED);
            case FAILED -> EnumSet.of(PENDING, SUCCESS);
            case SUCCESS -> EnumSet.of(REFUNDED);
            case REFUNDED -> EnumSet.noneOf(PaymentStatus.class);
        };
    }

    // Checks whether the status transition is allowed
    public boolean canTransitionTo(PaymentStatus target) {
        return allowedTransitions().contains(target);
    }
}

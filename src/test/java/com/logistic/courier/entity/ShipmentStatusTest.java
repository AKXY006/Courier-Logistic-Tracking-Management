package com.logistic.courier.entity;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class ShipmentStatusTest {

    @Test
    void allowsForwardTransitions() {
        assertThat(ShipmentStatus.PENDING.canTransitionTo(ShipmentStatus.PICKED_UP)).isTrue();
        assertThat(ShipmentStatus.PICKED_UP.canTransitionTo(ShipmentStatus.IN_TRANSIT)).isTrue();
        assertThat(ShipmentStatus.IN_TRANSIT.canTransitionTo(ShipmentStatus.OUT_FOR_DELIVERY))
                .isTrue();
        assertThat(ShipmentStatus.OUT_FOR_DELIVERY.canTransitionTo(ShipmentStatus.DELIVERED))
                .isTrue();
    }

    @Test
    void allowsCancellationBeforeDelivery() {
        assertThat(ShipmentStatus.PENDING.canTransitionTo(ShipmentStatus.CANCELLED)).isTrue();
        assertThat(ShipmentStatus.IN_TRANSIT.canTransitionTo(ShipmentStatus.CANCELLED)).isTrue();
    }

    @Test
    void rejectsInvalidOrTerminalTransitions() {
        assertThat(ShipmentStatus.PENDING.canTransitionTo(ShipmentStatus.DELIVERED)).isFalse();
        assertThat(ShipmentStatus.DELIVERED.canTransitionTo(ShipmentStatus.IN_TRANSIT)).isFalse();
        assertThat(ShipmentStatus.CANCELLED.canTransitionTo(ShipmentStatus.PENDING)).isFalse();
    }
}

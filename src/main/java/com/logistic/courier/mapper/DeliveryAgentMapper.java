package com.logistic.courier.mapper;

import com.logistic.courier.dto.DeliveryAgentResponse;
import com.logistic.courier.entity.DeliveryAgent;

public final class DeliveryAgentMapper {

    private DeliveryAgentMapper() {
    }

    public static DeliveryAgentResponse toResponse(DeliveryAgent agent) {
        if (agent == null) {
            return null;
        }
        return new DeliveryAgentResponse(
                agent.getDeliveryId(),
                agent.getName(),
                agent.getPhoneNumber(),
                agent.getVehicleNumber(),
                agent.getAvailable(),
                agent.getRating(),
                agent.getCreatedAt(),
                agent.getUpdatedAt());
    }
}

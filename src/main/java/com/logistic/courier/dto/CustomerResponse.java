package com.logistic.courier.dto;

import java.time.LocalDateTime;

public record CustomerResponse(
        Integer customerId,
        String customerName,
        String customerEmail,
        String customerPhoneNumber,
        String customerAddress,
        LocalDateTime createdAt,
        LocalDateTime updatedAt) {
}

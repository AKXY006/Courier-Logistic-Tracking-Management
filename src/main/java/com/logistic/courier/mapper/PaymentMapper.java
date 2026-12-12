package com.logistic.courier.mapper;

import com.logistic.courier.dto.PaymentResponse;
import com.logistic.courier.entity.Payment;

public final class PaymentMapper {

    private PaymentMapper() {
    }

    public static PaymentResponse toResponse(Payment payment) {
        if (payment == null) {
            return null;
        }
        return new PaymentResponse(
                payment.getPaymentId(),
                payment.getAmount(),
                payment.getPaymentType(),
                payment.getPaymentStatus(),
                payment.getPaymentDateTime(),
                payment.getCreatedAt(),
                payment.getUpdatedAt());
    }
}

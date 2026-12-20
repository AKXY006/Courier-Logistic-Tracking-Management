package com.logistic.courier.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.logistic.courier.entity.Payment;
import com.logistic.courier.entity.PaymentStatus;
import com.logistic.courier.exception.InvalidInputException;
import com.logistic.courier.exception.InvalidStatusException;
import com.logistic.courier.exception.ResourceInUseException;
import com.logistic.courier.exception.ResourceNotFoundException;
import com.logistic.courier.repository.PaymentRepository;
import com.logistic.courier.repository.ShipmentRepository;
import com.logistic.courier.util.ResponseStructure;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final ShipmentRepository shipmentRepository;

    @Transactional(readOnly = true)
    public ResponseEntity<ResponseStructure<List<Payment>>> findAll() {
        return ok("Payments retrieved successfully.", paymentRepository.findAll());
    }

    @Transactional(readOnly = true)
    public ResponseEntity<ResponseStructure<Payment>> findById(Integer paymentId) {
        return ok("Payment retrieved successfully.", getPayment(paymentId));
    }

    @Transactional
    public ResponseEntity<ResponseStructure<Payment>> updateStatus(
            Integer paymentId, PaymentStatus status) {

        if (status == null) {
            throw new InvalidInputException("Payment status is required.");
        }

        Payment payment = getPayment(paymentId);
        if (payment.getPaymentStatus() == status) {
            throw new InvalidStatusException(
                    "Payment is already in " + status + " status.");
        }
        if (!payment.getPaymentStatus().canTransitionTo(status)) {
            throw new InvalidStatusException(
                    "Cannot change payment status from " + payment.getPaymentStatus()
                            + " to " + status + ".");
        }

        payment.setPaymentStatus(status);
        Payment updated = paymentRepository.saveAndFlush(payment);
        return ok("Payment status updated successfully.", updated);
    }

    @Transactional
    public ResponseEntity<ResponseStructure<String>> delete(Integer paymentId) {
        Payment payment = getPayment(paymentId);
        if (shipmentRepository.existsByPaymentPaymentId(paymentId)) {
            throw new ResourceInUseException(
                    "Payment cannot be deleted because it belongs to a shipment.");
        }
        paymentRepository.delete(payment);
        return ok("Payment deleted successfully.", "Payment deleted successfully");
    }

    private Payment getPayment(Integer paymentId) {
        return paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Payment not found with id: " + paymentId));
    }

    private <T> ResponseEntity<ResponseStructure<T>> ok(String message, T data) {
        return ResponseEntity.ok(new ResponseStructure<>(HttpStatus.OK.value(), message, data));
    }
}

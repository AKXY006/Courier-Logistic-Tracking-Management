package com.logistic.courier.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.logistic.courier.entity.Payment;
import com.logistic.courier.service.PaymentService;
import com.logistic.courier.util.ResponseStructure;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @GetMapping
    public ResponseEntity<ResponseStructure<List<Payment>>> findAll() {
        return paymentService.findAll();
    }

    @GetMapping("/{paymentId}")
    public ResponseEntity<ResponseStructure<Payment>> findById(@PathVariable Integer paymentId) {
        return paymentService.findById(paymentId);
    }

    @PatchMapping("/{paymentId}/status")
    public ResponseEntity<ResponseStructure<Payment>> updateStatus(@PathVariable Integer paymentId,@RequestBody Payment request) {
        return paymentService.updateStatus(paymentId, request.getPaymentStatus());
    }

    @DeleteMapping("/{paymentId}")
    public ResponseEntity<ResponseStructure<String>> delete(@PathVariable Integer paymentId) {
        return paymentService.delete(paymentId);
    }
}

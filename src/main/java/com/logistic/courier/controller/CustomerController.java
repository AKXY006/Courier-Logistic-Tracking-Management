package com.logistic.courier.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.logistic.courier.entity.Customer;
import com.logistic.courier.service.CustomerService;
import com.logistic.courier.util.ResponseStructure;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/customers")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerService customerService;

    @PostMapping
    public ResponseEntity<ResponseStructure<Customer>> create(@Valid @RequestBody Customer customer) {
        return customerService.create(customer);
    }

    @GetMapping
    public ResponseEntity<ResponseStructure<List<Customer>>> findAll() {
        return customerService.findAll();
    }

    @GetMapping("/{customerId}")
    public ResponseEntity<ResponseStructure<Customer>> findById(@PathVariable Integer customerId) {
        return customerService.findById(customerId);
    }

    @GetMapping("/by-email/{email}")
    public ResponseEntity<ResponseStructure<Customer>> findByEmail(@PathVariable String email) {
        return customerService.findByEmail(email);
    }

    @GetMapping("/by-phone/{phoneNumber}")
    public ResponseEntity<ResponseStructure<Customer>> findByPhoneNumber(@PathVariable String phoneNumber) {
        return customerService.findByPhoneNumber(phoneNumber);
    }

    @PatchMapping("/{customerId}")
    public ResponseEntity<ResponseStructure<Customer>> update(@PathVariable Integer customerId,@RequestBody Customer customer) {
        return customerService.update(customerId, customer);
    }

    @DeleteMapping("/{customerId}")
    public ResponseEntity<ResponseStructure<String>> delete(@PathVariable Integer customerId) {
        return customerService.delete(customerId);
    }
}

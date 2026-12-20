package com.logistic.courier.service;

import java.net.URI;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.logistic.courier.entity.Customer;
import com.logistic.courier.exception.DuplicateResourceException;
import com.logistic.courier.exception.InvalidInputException;
import com.logistic.courier.exception.ResourceInUseException;
import com.logistic.courier.exception.ResourceNotFoundException;
import com.logistic.courier.repository.CustomerRepository;
import com.logistic.courier.repository.ShipmentRepository;
import com.logistic.courier.util.ResponseStructure;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final ShipmentRepository shipmentRepository;
    private final Validator validator;

    @Transactional
    public ResponseEntity<ResponseStructure<Customer>> create(Customer customer) {
        customer.setCustomerEmail(normalizeEmail(customer.getCustomerEmail()));
        if (customerRepository.existsByCustomerEmail(customer.getCustomerEmail())) {
            throw new DuplicateResourceException("Customer email is already in use.");
        }
        if (customerRepository.existsByCustomerPhoneNumber(customer.getCustomerPhoneNumber())) {
            throw new DuplicateResourceException("Customer phone number is already in use.");
        }

        customer.setCustomerId(null);
        Customer saved = customerRepository.saveAndFlush(customer);

        return ResponseEntity
                .created(URI.create("/api/customers/" + saved.getCustomerId()))
                .body(new ResponseStructure<>(HttpStatus.CREATED.value(),
                        "Customer created successfully.", saved));
    }

    @Transactional(readOnly = true)
    public ResponseEntity<ResponseStructure<List<Customer>>> findAll() {
        return ok("Customers retrieved successfully.", customerRepository.findAll());
    }

    @Transactional(readOnly = true)
    public ResponseEntity<ResponseStructure<Customer>> findById(Integer customerId) {
        return ok("Customer retrieved successfully.", getCustomer(customerId));
    }

    @Transactional(readOnly = true)
    public ResponseEntity<ResponseStructure<Customer>> findByEmail(String email) {
        Customer customer = customerRepository.findByCustomerEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Customer not found with email: " + email));
        return ok("Customer retrieved successfully.", customer);
    }

    @Transactional(readOnly = true)
    public ResponseEntity<ResponseStructure<Customer>> findByPhoneNumber(String phoneNumber) {
        Customer customer = customerRepository.findByCustomerPhoneNumber(phoneNumber)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Customer not found with phone number: " + phoneNumber));
        return ok("Customer retrieved successfully.", customer);
    }

    @Transactional
    public ResponseEntity<ResponseStructure<Customer>> update(Integer customerId, Customer request) {
        Customer customer = getCustomer(customerId);

        if (request.getCustomerName() != null) {
            customer.setCustomerName(request.getCustomerName());
        }
        String normalizedEmail = normalizeEmail(request.getCustomerEmail());
        if (normalizedEmail != null
                && !normalizedEmail.equals(customer.getCustomerEmail())) {
            if (customerRepository.existsByCustomerEmailAndCustomerIdNot(
                    normalizedEmail, customerId)) {
                throw new DuplicateResourceException("Customer email is already in use.");
            }
            customer.setCustomerEmail(normalizedEmail);
        }
        if (request.getCustomerPhoneNumber() != null
                && !request.getCustomerPhoneNumber().equals(customer.getCustomerPhoneNumber())) {
            if (customerRepository.existsByCustomerPhoneNumberAndCustomerIdNot(
                    request.getCustomerPhoneNumber(), customerId)) {
                throw new DuplicateResourceException("Customer phone number is already in use.");
            }
            customer.setCustomerPhoneNumber(request.getCustomerPhoneNumber());
        } 
        if (request.getCustomerAddress() != null) {
            customer.setCustomerAddress(request.getCustomerAddress());
        }

        validate(customer);
        Customer updated = customerRepository.saveAndFlush(customer);
        return ok("Customer updated successfully.", updated);
    }

    @Transactional
    public ResponseEntity<ResponseStructure<String>> delete(Integer customerId) {
        Customer customer = getCustomer(customerId);
        if (shipmentRepository.existsByCustomerCustomerId(customerId)) {
            throw new ResourceInUseException(
                    "Customer cannot be deleted because shipments are assigned to it.");
        }
        customerRepository.delete(customer);
        return ok("Customer deleted successfully.", "Customer deleted successfully");
    }

    private Customer getCustomer(Integer customerId) {
        return customerRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Customer not found with id: " + customerId));
    }

    private void validate(Customer customer) {
        Set<ConstraintViolation<Customer>> violations = validator.validate(customer);
        if (!violations.isEmpty()) {
            throw new InvalidInputException(violations.iterator().next().getMessage());
        }
    }

    private String normalizeEmail(String email) {
        return email == null ? null : email.trim().toLowerCase(Locale.ROOT);
    }

    private <T> ResponseEntity<ResponseStructure<T>> ok(String message, T data) {
        return ResponseEntity.ok(new ResponseStructure<>(HttpStatus.OK.value(), message, data));
    }
}

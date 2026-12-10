package com.logistic.courier.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.logistic.courier.entity.Customer;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Integer> {

    Optional<Customer> findByCustomerEmail(String customerEmail);

    Optional<Customer> findByCustomerPhoneNumber(String customerPhoneNumber);

    boolean existsByCustomerEmail(String customerEmail);

    boolean existsByCustomerEmailAndCustomerIdNot(String customerEmail, Integer customerId);

    boolean existsByCustomerPhoneNumber(String customerPhoneNumber);

    boolean existsByCustomerPhoneNumberAndCustomerIdNot(String customerPhoneNumber, Integer customerId);
}
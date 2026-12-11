package com.logistic.courier.mapper;

import com.logistic.courier.dto.CustomerResponse;
import com.logistic.courier.entity.Customer;

public final class CustomerMapper {

    private CustomerMapper() {
    }

    public static CustomerResponse toResponse(Customer customer) {
        if (customer == null) {
            return null;
        }
        return new CustomerResponse(
                customer.getCustomerId(),
                customer.getCustomerName(),
                customer.getCustomerEmail(),
                customer.getCustomerPhoneNumber(),
                customer.getCustomerAddress(),
                customer.getCreatedAt(),
                customer.getUpdatedAt());
    }
}

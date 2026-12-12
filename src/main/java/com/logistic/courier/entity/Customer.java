package com.logistic.courier.entity;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "customer")
@Getter
@Setter
@NoArgsConstructor
public class Customer extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "customer_id")
    private Integer customerId;

    @NotBlank(message = "Customer name is required")
    @Size(max = 100, message = "Customer name must not exceed 100 characters")
    @Column(name = "customer_name", nullable = false, length = 100)
    private String customerName;

    @NotBlank(message = "Customer email is required")
    @Email(message = "Customer email must be valid")
    @Size(max = 255, message = "Customer email must not exceed 255 characters")
    @Column(name = "customer_email", nullable = false, unique = true, length = 255)
    private String customerEmail;

    @NotBlank(message = "Customer phone number is required")
    @Pattern(regexp = "^\\d{10}$", message = "Customer phone number must contain exactly 10 digits")
    @Column(name = "customer_phone_number", nullable = false, unique = true, length = 10)
    private String customerPhoneNumber;

    @NotBlank(message = "Customer address is required")
    @Size(max = 255, message = "Customer address must not exceed 255 characters")
    @Column(name = "customer_address", nullable = false, length = 255)
    private String customerAddress;

    @JsonIgnore
    @OneToMany(mappedBy = "customer", cascade = CascadeType.PERSIST)
    private List<Shipment> shipments = new ArrayList<>();
}

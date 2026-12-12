package com.logistic.courier.entity;

import java.math.BigDecimal;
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
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "delivery_agent")
@Getter
@Setter
@NoArgsConstructor
public class DeliveryAgent extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "delivery_id")
    private Integer deliveryId;

    @NotBlank(message = "Delivery agent name is required")
    @Size(max = 100, message = "Delivery agent name must not exceed 100 characters")
    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @NotBlank(message = "Delivery agent phone number is required")
    @Pattern(regexp = "^\\d{10}$", message = "Delivery agent phone number must contain exactly 10 digits")
    @Column(name = "phone_number", nullable = false, unique = true, length = 10)
    private String phoneNumber;

    @NotBlank(message = "Vehicle number is required")
    @Pattern(regexp = "^[A-Za-z0-9-]{4,20}$", message = "Vehicle number must contain 4 to 20 letters, digits or hyphens")
    @Column(name = "vehicle_number", nullable = false, unique = true, length = 20)
    private String vehicleNumber;

    @NotNull(message = "Availability is required")
    @Column(name = "available", nullable = false)
    private Boolean available;

    @NotNull(message = "Rating is required")
    @DecimalMin(value = "0.0", message = "Rating must be between 0 and 5")
    @DecimalMax(value = "5.0", message = "Rating must be between 0 and 5")
    @Column(name = "rating", nullable = false, precision = 2, scale = 1)
    private BigDecimal rating;

    @JsonIgnore
    @OneToMany(mappedBy = "deliveryAgent", cascade = CascadeType.PERSIST)
    private List<Shipment> shipments = new ArrayList<>();
}

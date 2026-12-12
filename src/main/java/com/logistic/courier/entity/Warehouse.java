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
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "warehouse")
@Getter
@Setter
@NoArgsConstructor
public class Warehouse extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "warehouse_id")
    private Integer warehouseId;

    @NotBlank(message = "Warehouse name is required")
    @Size(max = 100, message = "Warehouse name must not exceed 100 characters")
    @Column(name = "warehouse_name", nullable = false, length = 100)
    private String warehouseName;

    @NotBlank(message = "Warehouse location is required")
    @Size(max = 255, message = "Warehouse location must not exceed 255 characters")
    @Column(name = "warehouse_location", nullable = false, length = 255)
    private String warehouseLocation;

    @NotNull(message = "Warehouse capacity is required")
    @Positive(message = "Warehouse capacity must be greater than zero")
    @Column(name = "capacity", nullable = false)
    private Integer capacity;

    @NotBlank(message = "Warehouse phone number is required")
    @Pattern(regexp = "^\\d{10}$", message = "Warehouse phone number must contain exactly 10 digits")
    @Column(name = "warehouse_phone_number", nullable = false, unique = true, length = 10)
    private String warehousePhoneNumber;

    @JsonIgnore
    @OneToMany(mappedBy = "warehouse", cascade = CascadeType.PERSIST)
    private List<Shipment> shipments = new ArrayList<>();
}

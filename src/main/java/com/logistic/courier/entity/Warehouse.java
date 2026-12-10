package com.logistic.courier.entity;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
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

    @Column(name = "warehouse_name", nullable = false, length = 100)
    private String warehouseName;

    @Column(name = "warehouse_location", nullable = false, length = 255)
    private String warehouseLocation;

    @Column(name = "capacity", nullable = false)
    private Integer capacity;

    @Column(name = "warehouse_phone_number", nullable = false, unique = true, length = 10)
    private String warehousePhoneNumber;

    @OneToMany(mappedBy = "warehouse", cascade = CascadeType.PERSIST)
    private List<Shipment> shipments = new ArrayList<>();
}

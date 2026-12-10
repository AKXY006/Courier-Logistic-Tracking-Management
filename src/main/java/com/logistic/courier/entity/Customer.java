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
@Table(name = "customer")
@Getter
@Setter
@NoArgsConstructor
public class Customer extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "customer_id")
    private Integer customerId;

    @Column(name = "customer_name", nullable = false, length = 100)
    private String customerName;

    @Column(name = "customer_email", nullable = false, unique = true, length = 255)
    private String customerEmail;

    @Column(name = "customer_phone_number", nullable = false, unique = true, length = 10)
    private String customerPhoneNumber;

    @Column(name = "customer_address", nullable = false, length = 255)
    private String customerAddress;

    @OneToMany(mappedBy = "customer", cascade = CascadeType.PERSIST)
    private List<Shipment> shipments = new ArrayList<>();
}

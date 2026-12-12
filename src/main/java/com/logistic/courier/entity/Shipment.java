package com.logistic.courier.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.hibernate.annotations.CreationTimestamp;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(
        name = "shipment",
        indexes = {
                @Index(name = "idx_shipment_status", columnList = "status"),
                @Index(name = "idx_shipment_delivery_date", columnList = "delivery_date"),
                @Index(name = "idx_shipment_customer", columnList = "customer_id"),
                @Index(name = "idx_shipment_warehouse", columnList = "warehouse_id"),
                @Index(name = "idx_shipment_delivery_agent", columnList = "delivery_agent_id")
        })
@Getter
@Setter
@NoArgsConstructor
public class Shipment extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "shipment_id")
    private Integer shipmentId;

    @NotBlank(message = "Tracking number is required")
    @Pattern(regexp = "^[A-Za-z0-9-]{6,30}$",
            message = "Tracking number must contain 6 to 30 letters, digits or hyphens")
    @Column(name = "tracking_number", nullable = false, unique = true, length = 30)
    private String trackingNumber;

    @NotBlank(message = "Source is required")
    @Size(max = 255, message = "Source must not exceed 255 characters")
    @Column(name = "source", nullable = false, length = 255)
    private String source;

    @NotBlank(message = "Destination is required")
    @Size(max = 255, message = "Destination must not exceed 255 characters")
    @Column(name = "destination", nullable = false, length = 255)
    private String destination;

    @CreationTimestamp
    @Column(name = "shipment_date_time", nullable = false, updatable = false)
    private LocalDateTime shipmentDateTime;

    @NotNull(message = "Delivery date is required")
    @Column(name = "delivery_date", nullable = false)
    private LocalDate deliveryDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private ShipmentStatus status;

    @NotNull(message = "Customer is required")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @NotNull(message = "Warehouse is required")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "warehouse_id", nullable = false)
    private Warehouse warehouse;

    @NotNull(message = "Delivery agent is required")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "delivery_agent_id", nullable = false)
    private DeliveryAgent deliveryAgent;

    @Valid
    @NotNull(message = "Payment details are required")
    @OneToOne(mappedBy = "shipment", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private Payment payment;

    @Valid
    @NotNull(message = "Parcel details are required")
    @OneToOne(mappedBy = "shipment", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private Parcel parcel;

    @JsonIgnore
    @OneToMany(mappedBy = "shipment", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<TrackingHistory> trackingHistory = new ArrayList<>();

    /**
     We use this method to maintain a bidirectional relationship between Shipment and TrackingHistory
    entities. It adds the tracking history to the Shipment collection and also sets the parent Shipment 
    reference in the TrackingHistory object.
     */
    public void addTrackingHistory(TrackingHistory history) {
        trackingHistory.add(history);
        history.setShipment(this);
    }
}

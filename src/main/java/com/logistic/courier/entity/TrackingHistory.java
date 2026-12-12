package com.logistic.courier.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;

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
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(
        name = "tracking_history",
        indexes = {
                @Index(name = "idx_tracking_history_shipment", columnList = "shipment_id"),
                @Index(name = "idx_tracking_history_status", columnList = "tracking_status")
        })
@Getter
@Setter
@NoArgsConstructor
public class TrackingHistory extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "tracking_history_id")
    private Integer trackingHistoryId;

    @NotBlank(message = "Location is required")
    @Size(max = 255, message = "Location must not exceed 255 characters")
    @Column(name = "location", nullable = false, length = 255)
    private String location;

    @NotBlank(message = "Remarks are required")
    @Size(max = 1000, message = "Remarks must not exceed 1000 characters")
    @Column(name = "remarks", nullable = false, length = 1000)
    private String remarks;

    @NotNull(message = "Tracking status is required")
    @Enumerated(EnumType.STRING)
    @Column(name = "tracking_status", nullable = false, length = 30)
    private TrackingStatus trackingStatus;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "shipment_id", nullable = false)
    private Shipment shipment;

    /** Read-only helper so the JSON response shows the owning shipment id. */
    public Integer getShipmentId() {
        return shipment != null ? shipment.getShipmentId() : null;
    }
}

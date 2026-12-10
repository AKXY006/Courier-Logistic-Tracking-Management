package com.logistic.courier.entity;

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

    @Column(name = "location", nullable = false, length = 255)
    private String location;

    @Column(name = "remarks", nullable = false, length = 1000)
    private String remarks;

    @Enumerated(EnumType.STRING)
    @Column(name = "tracking_status", nullable = false, length = 30)
    private TrackingStatus trackingStatus;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "shipment_id", nullable = false)
    private Shipment shipment;
}

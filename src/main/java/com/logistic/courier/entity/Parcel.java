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
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "parcel")
@Getter
@Setter
@NoArgsConstructor
public class Parcel extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "parcel_id")
    private Integer parcelId;

    @NotNull(message = "Parcel type is required")
    @Enumerated(EnumType.STRING)
    @Column(name = "parcel_type", nullable = false, length = 20)
    private ParcelType parcelType;

    @NotNull(message = "Fragile flag is required")
    @Column(name = "fragile", nullable = false)
    private Boolean fragile;

    @NotNull(message = "Parcel weight is required")
    @Positive(message = "Parcel weight must be greater than zero")
    @Column(name = "weight", nullable = false)
    private Integer weight;

    @JsonIgnore
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "shipment_id", nullable = false, unique = true)
    private Shipment shipment;

    /** Read-only helper so the JSON response shows the owning shipment id. */
    public Integer getShipmentId() {
        return shipment != null ? shipment.getShipmentId() : null;
    }
}

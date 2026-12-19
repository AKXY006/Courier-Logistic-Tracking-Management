package com.logistic.courier.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.logistic.courier.entity.Parcel;
import com.logistic.courier.entity.ParcelType;
import com.logistic.courier.exception.ResourceInUseException;
import com.logistic.courier.exception.ResourceNotFoundException;
import com.logistic.courier.repository.ParcelRepository;
import com.logistic.courier.repository.ShipmentRepository;
import com.logistic.courier.util.ResponseStructure;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ParcelService {

    private final ParcelRepository parcelRepository;
    private final ShipmentRepository shipmentRepository;

    @Transactional(readOnly = true)
    public ResponseEntity<ResponseStructure<List<Parcel>>> findAll() {
        return ok("Parcels retrieved successfully.", parcelRepository.findAll());
    }

    @Transactional(readOnly = true)
    public ResponseEntity<ResponseStructure<Parcel>> findById(Integer parcelId) {
        return ok("Parcel retrieved successfully.", getParcel(parcelId));
    }

    @Transactional(readOnly = true)
    public ResponseEntity<ResponseStructure<List<Parcel>>> findByType(ParcelType parcelType) {
        return ok("Parcels retrieved successfully.",
                parcelRepository.findByParcelType(parcelType));
    }

    @Transactional
    public ResponseEntity<ResponseStructure<String>> delete(Integer parcelId) {
        Parcel parcel = getParcel(parcelId);
        if (shipmentRepository.existsByParcelParcelId(parcelId)) {
            throw new ResourceInUseException(
                    "Parcel cannot be deleted because it belongs to a shipment.");
        }
        parcelRepository.delete(parcel);
        return ok("Parcel deleted successfully.", "Parcel deleted successfully");
    }

    private Parcel getParcel(Integer parcelId) {
        return parcelRepository.findById(parcelId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Parcel not found with id: " + parcelId));
    }

    private <T> ResponseEntity<ResponseStructure<T>> ok(String message, T data) {
        return ResponseEntity.ok(new ResponseStructure<>(HttpStatus.OK.value(), message, data));
    }
}

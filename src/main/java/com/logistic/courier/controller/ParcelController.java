package com.logistic.courier.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.logistic.courier.entity.Parcel;
import com.logistic.courier.entity.ParcelType;
import com.logistic.courier.service.ParcelService;
import com.logistic.courier.util.ResponseStructure;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/parcels")
@RequiredArgsConstructor
public class ParcelController {

    private final ParcelService parcelService;

    @GetMapping
    public ResponseEntity<ResponseStructure<List<Parcel>>> findAll() {
        return parcelService.findAll();
    }

    @GetMapping("/{parcelId}")
    public ResponseEntity<ResponseStructure<Parcel>> findById(@PathVariable Integer parcelId) {
        return parcelService.findById(parcelId);
    }

    @GetMapping("/type/{parcelType}")
    public ResponseEntity<ResponseStructure<List<Parcel>>> findByType(@PathVariable ParcelType parcelType) {
        return parcelService.findByType(parcelType);
    }

    @DeleteMapping("/{parcelId}")
    public ResponseEntity<ResponseStructure<String>> delete(@PathVariable Integer parcelId) {
        return parcelService.delete(parcelId);
    }
}

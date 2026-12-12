package com.logistic.courier.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.logistic.courier.entity.Parcel;
import com.logistic.courier.entity.ParcelType;

@Repository
public interface ParcelRepository extends JpaRepository<Parcel, Integer> {

    List<Parcel> findByParcelType(ParcelType parcelType);
}

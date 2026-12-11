package com.logistic.courier.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.logistic.courier.entity.Parcel;
import com.logistic.courier.entity.ParcelType;

@Repository
public interface ParcelRepository extends JpaRepository<Parcel, Integer> {

    Page<Parcel> findByParcelType(ParcelType parcelType, Pageable pageable);
}

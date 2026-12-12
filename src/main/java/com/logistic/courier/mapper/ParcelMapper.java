package com.logistic.courier.mapper;

import com.logistic.courier.dto.ParcelResponse;
import com.logistic.courier.entity.Parcel;

public final class ParcelMapper {

    private ParcelMapper() {
    }

    public static ParcelResponse toResponse(Parcel parcel) {
        if (parcel == null) {
            return null;
        }
        return new ParcelResponse(
                parcel.getParcelId(),
                parcel.getParcelType(),
                parcel.getFragile(),
                parcel.getDimension(),
                parcel.getCreatedAt(),
                parcel.getUpdatedAt());
    }
}

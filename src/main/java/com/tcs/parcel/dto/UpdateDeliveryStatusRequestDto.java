package com.tcs.parcel.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UpdateDeliveryStatusRequestDto {
    @NotNull(message = "New parcel status is required")
    private String newParcelStatus;
}
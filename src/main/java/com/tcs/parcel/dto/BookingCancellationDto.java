package com.tcs.parcel.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class BookingCancellationDto {
    @NotBlank(message = "Booking ID is required")
    private String bookingId;
}
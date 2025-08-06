package com.tcs.parcel.dto;

import jakarta.validation.constraints.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class OfficerBookingRequestDto {
    // Customer details - required for walk-in customers
    @NotBlank(message = "Customer name is required")
    private String customerName;

    @NotBlank(message = "Customer email is required")
    @Email(message = "Invalid email format")
    private String customerEmail;

    @NotBlank(message = "Customer mobile number is required")
    @Pattern(regexp = "^\\+[1-9]\\d{1,14}$", message = "Invalid mobile number format")
    private String customerMobile;

    @NotBlank(message = "Customer address is required")
    private String customerAddress;

    // Parcel details
    @NotBlank
    private String receiverName;

    @NotBlank
    private String receiverAddress;

    @NotBlank
    private String receiverPin;

    @NotBlank
    private String receiverMobile;

    @Min(1)
    private int parcelWeightInGram;

    @NotBlank
    private String parcelContentsDescription;

    @NotBlank
    private String parcelDeliveryType;

    @NotBlank
    private String parcelPackingPreference;

    @NotNull
    private LocalDateTime parcelPickupTime;

    @NotNull
    private LocalDateTime parcelDropoffTime;
}
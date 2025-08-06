package com.tcs.parcel.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class PaymentRequestDto {
    @NotBlank(message = "Booking ID is required")
    private String bookingId;

    @NotBlank(message = "Card number is required")
    @Pattern(regexp = "^\\d{16}$", message = "Card number must be exactly 16 digits")
    private String cardNumber;

    @NotBlank(message = "Expiry date is required")
    @Pattern(regexp = "^(0[1-9]|1[0-2])/\\d{2}$", message = "Expiry date must be in MM/YY format")
    private String expiryDate;

    @NotBlank(message = "CVV is required")
    @Pattern(regexp = "^\\d{3,4}$", message = "CVV must be 3 or 4 digits")
    private String cvv;

    @NotBlank(message = "Cardholder name is required")
    @Size(min = 2, max = 50, message = "Cardholder name must be between 2 and 50 characters")
    private String cardHolderName;
}
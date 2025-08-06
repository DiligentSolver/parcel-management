package com.tcs.parcel.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ForgotPasswordDto {
    @NotBlank(message = "Customer ID is required")
    private String customerId;
}
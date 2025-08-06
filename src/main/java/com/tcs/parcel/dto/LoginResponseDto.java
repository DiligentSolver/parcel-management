package com.tcs.parcel.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class LoginResponseDto {
    private String token;
    private String customerId;
    private String customerName;
    private String email;
}

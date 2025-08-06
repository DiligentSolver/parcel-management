package com.tcs.parcel.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class CustomerRegistrationDto {
    @NotBlank
    @Size(max = 50)
    private String customerName;

    @NotBlank
    @Email
    private String email;

    @NotBlank
    @Pattern(regexp = "^\\+[1-9]\\d{1,14}$")
    private String mobileNumber;

    @NotBlank
    private String address;

    @NotBlank
    @Size(min = 8, max = 30)
    @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$")
    private String password;

    @NotBlank
    private String confirmPassword;

    private String preferences;
}

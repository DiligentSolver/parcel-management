package com.tcs.parcel.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class UpdatePickupDropRequestDto {
    @NotNull(message = "New pickup time is required")
    private LocalDateTime newPickupTime;

    @NotNull(message = "New drop-off time is required")
    private LocalDateTime newDropoffTime;
}
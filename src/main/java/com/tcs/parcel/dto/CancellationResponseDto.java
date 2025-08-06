package com.tcs.parcel.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class CancellationResponseDto {
    private String bookingId;
    private String customerName;
    private String message;
    private String status;
    private double refundAmount;
    private LocalDateTime cancellationTime;
    private String cancellationReason;
}
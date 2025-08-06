package com.tcs.parcel.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class PaymentResponseDto {
    private String paymentId;
    private String transactionId;
    private String bookingId;
    private Double amount;
    private String paymentStatus;
    private String cardHolderName;
    private String maskedCardNumber;
    private LocalDateTime paymentTime;
    private String message;
}
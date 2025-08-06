package com.tcs.parcel.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class FeedbackResponseDto {
    private Long id;
    private String bookingId;
    private String customerName;
    private String customerEmail;
    private Integer rating;
    private String feedbackDescription;
    private LocalDateTime feedbackDate;

    // Additional booking details for officer view
    private String receiverName;
    private String receiverAddress;
    private LocalDateTime deliveryDate;
}
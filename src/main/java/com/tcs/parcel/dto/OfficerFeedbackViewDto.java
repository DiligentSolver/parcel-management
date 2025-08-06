package com.tcs.parcel.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class OfficerFeedbackViewDto {
    private String orderId; // Booking ID
    private String customerName;
    private String feedbackDescription;
    private Integer rating;
    private LocalDateTime dateAndTime; // Feedback date and time
}
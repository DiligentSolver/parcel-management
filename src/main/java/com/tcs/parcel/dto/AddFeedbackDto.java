package com.tcs.parcel.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class AddFeedbackDto {
    @NotBlank(message = "Booking ID is required")
    private String bookingId;

    @NotNull(message = "Rating is required")
    @Min(value = 1, message = "Rating must be between 1 and 5")
    @Max(value = 5, message = "Rating must be between 1 and 5")
    private Integer rating;

    @Size(max = 1000, message = "Feedback description cannot exceed 1000 characters")
    private String feedbackDescription;
}
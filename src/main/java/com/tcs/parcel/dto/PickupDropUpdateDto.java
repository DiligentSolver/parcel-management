package com.tcs.parcel.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class PickupDropUpdateDto {
    // Display fields (read-only)
    private String bookingId;
    private String fullName; // Customer's full name
    private String address; // Customer's address
    private String receiverName; // Receiver's name
    private String receiverAddress; // Receiver's address
    private LocalDateTime dateOfBooking;
    private String parcelStatus;
    private LocalDateTime currentPickupTime;
    private LocalDateTime currentDropoffTime;

    // Update fields
    private LocalDateTime newPickupTime;
    private LocalDateTime newDropoffTime;
}
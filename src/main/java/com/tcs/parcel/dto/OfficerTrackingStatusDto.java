package com.tcs.parcel.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class OfficerTrackingStatusDto {
    private String bookingId;
    private String fullName; // Customer's full name
    private String address; // Customer's address
    private String receiverName; // Receiver's name
    private String receiverAddress; // Receiver's address
    private LocalDateTime dateOfBooking;
    private String parcelStatus;
    private String customerEmail;
    private String customerMobile;
    private String customerId;
}
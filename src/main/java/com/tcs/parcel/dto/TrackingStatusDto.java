package com.tcs.parcel.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class TrackingStatusDto {
    private String bookingId;
    private String receiverName;
    private String receiverAddress;
    private LocalDateTime dateOfBooking;
    private String parcelStatus;
    private String customerName;
    private String customerEmail;
    private String customerMobile;
    private String customerAddress;
}
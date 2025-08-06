package com.tcs.parcel.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class InvoiceDto {
    // Invoice Information
    private String bookingId;
    private String paymentId;
    private String transactionId;
    private String invoiceNumber;

    // Receiver Information
    private String receiverName;
    private String receiverAddress;
    private String receiverPin;
    private String receiverMobile;

    // Parcel Information
    private Integer parcelWeightInGram;
    private String parcelContentsDescription;
    private String parcelDeliveryType;
    private String parcelPackingPreference;
    private LocalDateTime parcelPickupTime;
    private LocalDateTime parcelDropoffTime;
    private Double parcelServiceCost;
    private LocalDateTime parcelPaymentTime;

    // Customer Information
    private String customerName;
    private String customerEmail;
    private String customerMobile;
    private String customerAddress;
    private String customerId;

    // Payment Information
    private String paymentStatus;
    private String cardHolderName;
    private String maskedCardNumber;
    private LocalDateTime paymentDate;

    // Invoice Metadata
    private LocalDateTime invoiceGeneratedDate;
    private String invoiceStatus;
}
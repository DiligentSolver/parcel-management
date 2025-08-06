package com.tcs.parcel.service;

import com.tcs.parcel.dto.InvoiceDto;
import com.tcs.parcel.entity.Payment;
import com.tcs.parcel.entity.ParcelBooking;
import com.tcs.parcel.entity.User;
import com.tcs.parcel.repository.PaymentRepository;
import com.tcs.parcel.repository.ParcelBookingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Random;

@Service
public class InvoiceService {

    @Autowired
    private ParcelBookingRepository parcelBookingRepository;

    @Autowired
    private PaymentRepository paymentRepository;

    public InvoiceDto generateInvoice(String bookingId, User customer) {
        // Find the booking
        ParcelBooking booking = parcelBookingRepository.findByBookingId(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("Booking not found with ID: " + bookingId));

        // Check if booking belongs to the customer
        if (booking.getCustomer() == null || !booking.getCustomer().getId().equals(customer.getId())) {
            throw new IllegalArgumentException("You can only generate invoice for your own bookings");
        }

        // Find the payment for this booking
        Payment payment = paymentRepository.findByBooking(booking)
                .orElseThrow(() -> new IllegalArgumentException("Payment not found for booking ID: " + bookingId));

        // Check if payment is successful
        if (payment.getPaymentStatus() != Payment.PaymentStatus.SUCCESS) {
            throw new IllegalArgumentException("Invoice can only be generated for successful payments");
        }

        return convertToInvoiceDto(booking, payment);
    }

    private InvoiceDto convertToInvoiceDto(ParcelBooking booking, Payment payment) {
        InvoiceDto invoice = new InvoiceDto();

        // Invoice Information
        invoice.setBookingId(booking.getBookingId());
        invoice.setPaymentId(payment.getPaymentId());
        invoice.setTransactionId(payment.getTransactionId());
        invoice.setInvoiceNumber(generateInvoiceNumber(booking.getBookingId()));

        // Receiver Information
        invoice.setReceiverName(booking.getReceiverName());
        invoice.setReceiverAddress(booking.getReceiverAddress());
        invoice.setReceiverPin(booking.getReceiverPin());
        invoice.setReceiverMobile(booking.getReceiverMobile());

        // Parcel Information
        invoice.setParcelWeightInGram(booking.getParcelWeightInGram());
        invoice.setParcelContentsDescription(booking.getParcelContentsDescription());
        invoice.setParcelDeliveryType(booking.getParcelDeliveryType());
        invoice.setParcelPackingPreference(booking.getParcelPackingPreference());
        invoice.setParcelPickupTime(booking.getParcelPickupTime());
        invoice.setParcelDropoffTime(booking.getParcelDropoffTime());
        invoice.setParcelServiceCost(booking.getParcelServiceCost());
        invoice.setParcelPaymentTime(payment.getPaymentTime());

        // Customer Information
        if (booking.getCustomer() != null) {
            invoice.setCustomerName(booking.getCustomer().getCustomerName());
            invoice.setCustomerEmail(booking.getCustomer().getEmail());
            invoice.setCustomerMobile(booking.getCustomer().getMobileNumber());
            invoice.setCustomerAddress(booking.getCustomer().getAddress());
            invoice.setCustomerId(booking.getCustomer().getCustomerId());
        }

        // Payment Information
        invoice.setPaymentStatus(payment.getPaymentStatus().name());
        invoice.setCardHolderName(payment.getCardHolderName());
        invoice.setMaskedCardNumber(payment.getMaskedCardNumber());
        invoice.setPaymentDate(payment.getPaymentTime());

        // Invoice Metadata
        invoice.setInvoiceGeneratedDate(LocalDateTime.now());
        invoice.setInvoiceStatus("GENERATED");

        return invoice;
    }

    private String generateInvoiceNumber(String bookingId) {
        // Generate invoice number based on booking ID and current timestamp
        String timestamp = String.valueOf(System.currentTimeMillis()).substring(8);
        return "INV-" + bookingId.substring(4) + "-" + timestamp;
    }
}
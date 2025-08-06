package com.tcs.parcel.service;

import com.tcs.parcel.dto.PaymentRequestDto;
import com.tcs.parcel.dto.PaymentResponseDto;
import com.tcs.parcel.entity.Payment;
import com.tcs.parcel.entity.ParcelBooking;
import com.tcs.parcel.entity.User;
import com.tcs.parcel.repository.PaymentRepository;
import com.tcs.parcel.repository.ParcelBookingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class PaymentService {

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private ParcelBookingRepository parcelBookingRepository;

    // Hardcoded valid test cards for simulation
    private static final Set<String> VALID_TEST_CARDS = Set.of(
            "4111111111111111", // Visa
            "5555555555554444", // Mastercard
            "378282246310005", // American Express (15 digits - but we'll pad to 16 for validation)
            "6011111111111117" // Discover
    );

    public PaymentResponseDto processPayment(PaymentRequestDto paymentDto, User customer) {
        // Find the booking
        ParcelBooking booking = parcelBookingRepository.findByBookingId(paymentDto.getBookingId())
                .orElseThrow(
                        () -> new IllegalArgumentException("Booking not found with ID: " + paymentDto.getBookingId()));

        // Check if booking belongs to the customer
        if (booking.getCustomer() == null || !booking.getCustomer().getId().equals(customer.getId())) {
            throw new IllegalArgumentException("You can only make payment for your own bookings");
        }

        // Check if payment already exists for this booking
        Optional<Payment> existingPayment = paymentRepository.findByBooking(booking);
        if (existingPayment.isPresent() && existingPayment.get().getPaymentStatus() == Payment.PaymentStatus.SUCCESS) {
            throw new IllegalArgumentException("Payment has already been completed for this booking");
        }

        // Validate card expiry date
        if (!isValidExpiryDate(paymentDto.getExpiryDate())) {
            return createFailedPaymentResponse(paymentDto, "Card has expired or invalid expiry date");
        }

        // Process payment with test card validation
        boolean paymentSuccess = validateTestCard(paymentDto.getCardNumber());

        Payment payment = new Payment();
        payment.setPaymentId(generateUniquePaymentId());
        payment.setTransactionId(generateUniqueTransactionId());
        payment.setBooking(booking);
        payment.setCustomer(customer);
        payment.setAmount(booking.getParcelServiceCost());
        payment.setCardHolderName(paymentDto.getCardHolderName());
        payment.setMaskedCardNumber(maskCardNumber(paymentDto.getCardNumber()));

        if (paymentSuccess) {
            payment.setPaymentStatus(Payment.PaymentStatus.SUCCESS);
            // Update booking status to BOOKED after successful payment
            booking.setParcelStatus(ParcelBooking.ParcelStatus.BOOKED);
            parcelBookingRepository.save(booking);
        } else {
            payment.setPaymentStatus(Payment.PaymentStatus.FAILED);
        }

        Payment savedPayment = paymentRepository.save(payment);
        return convertToPaymentResponseDto(savedPayment, paymentSuccess);
    }

    private boolean validateTestCard(String cardNumber) {
        // Simulate real-time payment processing with test cards
        return VALID_TEST_CARDS.contains(cardNumber);
    }

    private boolean isValidExpiryDate(String expiryDate) {
        try {
            String[] parts = expiryDate.split("/");
            int month = Integer.parseInt(parts[0]);
            int year = 2000 + Integer.parseInt(parts[1]); // Convert YY to YYYY

            YearMonth cardExpiry = YearMonth.of(year, month);
            YearMonth currentMonth = YearMonth.now();

            return !cardExpiry.isBefore(currentMonth);
        } catch (Exception e) {
            return false;
        }
    }

    private String maskCardNumber(String cardNumber) {
        if (cardNumber.length() < 4) {
            return "**** **** **** ****";
        }
        String lastFour = cardNumber.substring(cardNumber.length() - 4);
        return "**** **** **** " + lastFour;
    }

    private PaymentResponseDto createFailedPaymentResponse(PaymentRequestDto paymentDto, String errorMessage) {
        PaymentResponseDto response = new PaymentResponseDto();
        response.setPaymentStatus("FAILED");
        response.setMessage(errorMessage);
        response.setBookingId(paymentDto.getBookingId());
        response.setCardHolderName(paymentDto.getCardHolderName());
        response.setMaskedCardNumber(maskCardNumber(paymentDto.getCardNumber()));
        response.setPaymentTime(LocalDateTime.now());
        return response;
    }

    private PaymentResponseDto convertToPaymentResponseDto(Payment payment, boolean success) {
        PaymentResponseDto dto = new PaymentResponseDto();
        dto.setPaymentId(payment.getPaymentId());
        dto.setTransactionId(payment.getTransactionId());
        dto.setBookingId(payment.getBooking().getBookingId());
        dto.setAmount(payment.getAmount());
        dto.setPaymentStatus(payment.getPaymentStatus().name());
        dto.setCardHolderName(payment.getCardHolderName());
        dto.setMaskedCardNumber(payment.getMaskedCardNumber());
        dto.setPaymentTime(payment.getPaymentTime());

        if (success) {
            dto.setMessage("Payment processed successfully! Your booking is confirmed.");
        } else {
            dto.setMessage("Payment failed. Please check your card details and try again.");
        }

        return dto;
    }

    private String generateUniquePaymentId() {
        Random random = new Random();
        String paymentId;
        do {
            paymentId = "PAY" + String.format("%08d", random.nextInt(100000000));
        } while (paymentRepository.existsByPaymentId(paymentId));
        return paymentId;
    }

    private String generateUniqueTransactionId() {
        Random random = new Random();
        String transactionId;
        do {
            transactionId = "TXN" + String.format("%012d", random.nextLong() % 1000000000000L);
        } while (paymentRepository.existsByTransactionId(transactionId));
        return transactionId;
    }

    public List<String> getValidTestCards() {
        return List.of(
                "4111111111111111", // Visa
                "5555555555554444", // Mastercard
                "3782822463100005", // American Express (padded to 16 digits)
                "6011111111111117" // Discover
        );
    }
}
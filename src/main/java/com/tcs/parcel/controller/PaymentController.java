package com.tcs.parcel.controller;

import com.tcs.parcel.dto.InvoiceDto;
import com.tcs.parcel.dto.PaymentRequestDto;
import com.tcs.parcel.dto.PaymentResponseDto;
import com.tcs.parcel.entity.Role;
import com.tcs.parcel.entity.User;
import com.tcs.parcel.service.InvoiceService;
import com.tcs.parcel.service.PaymentService;
import com.tcs.parcel.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/payment")
public class PaymentController {

    @Autowired
    private PaymentService paymentService;

    @Autowired
    private InvoiceService invoiceService;

    @Autowired
    private UserService userService;

    @PostMapping("/process")
    public ResponseEntity<?> processPayment(@Valid @RequestBody PaymentRequestDto paymentDto,
            Authentication authentication) {
        // Get the authenticated user
        String email = authentication.getName();
        User customer = userService.findByEmail(email);
        if (customer == null) {
            return ResponseEntity.badRequest().body("Invalid user");
        }

        // Only customers can make payments
        if (!Role.CUSTOMER.equals(customer.getRole())) {
            return ResponseEntity.badRequest().body("Only customers can make payments");
        }

        try {
            PaymentResponseDto response = paymentService.processPayment(paymentDto, customer);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Payment processing failed. Please try again.");
        }
    }

    @GetMapping("/invoice/{bookingId}")
    public ResponseEntity<?> generateInvoice(@PathVariable String bookingId, Authentication authentication) {
        // Get the authenticated user
        String email = authentication.getName();
        User customer = userService.findByEmail(email);
        if (customer == null) {
            return ResponseEntity.badRequest().body("Invalid user");
        }

        // Only customers can generate their invoices
        if (!Role.CUSTOMER.equals(customer.getRole())) {
            return ResponseEntity.badRequest().body("Only customers can generate invoices");
        }

        try {
            InvoiceDto invoice = invoiceService.generateInvoice(bookingId, customer);
            return ResponseEntity.ok(invoice);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Failed to generate invoice. Please try again.");
        }
    }

    @GetMapping("/test-cards")
    public ResponseEntity<?> getTestCards() {
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Valid test cards for payment simulation");
        response.put("testCards", List.of(
                Map.of("number", "4111111111111111", "type", "Visa", "cvv", "123", "expiry", "12/25"),
                Map.of("number", "5555555555554444", "type", "Mastercard", "cvv", "456", "expiry", "11/26"),
                Map.of("number", "3782822463100005", "type", "American Express", "cvv", "1234", "expiry", "10/27"),
                Map.of("number", "6011111111111117", "type", "Discover", "cvv", "789", "expiry", "09/28")));
        response.put("note",
                "Use any of these card numbers with valid expiry dates and CVV for successful payment simulation");

        return ResponseEntity.ok(response);
    }
}
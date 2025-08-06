package com.tcs.parcel.controller;

import com.tcs.parcel.dto.ParcelBookingRequestDto;
import com.tcs.parcel.entity.ParcelBooking;
import com.tcs.parcel.entity.User;
import com.tcs.parcel.service.ParcelBookingService;
import com.tcs.parcel.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/parcel")
public class ParcelBookingController {
    @Autowired
    private ParcelBookingService parcelBookingService;
    @Autowired
    private UserService userService;

    @PostMapping("/book")
    public ResponseEntity<?> bookParcel(@Valid @RequestBody ParcelBookingRequestDto dto,
            Authentication authentication) {
        // Get the authenticated user
        String email = authentication.getName();
        User customer = userService.findByEmail("rahulpase68@gmail.com");
        if (customer == null) {
            return ResponseEntity.badRequest().body("Invalid user");
        }
        ParcelBooking booking = parcelBookingService.createBooking(dto, customer);
        return ResponseEntity.ok(booking);
    }
}
package com.tcs.parcel.controller;

import com.tcs.parcel.dto.CustomerRegistrationDto;
import com.tcs.parcel.dto.LoginDto;
import com.tcs.parcel.dto.LoginResponseDto;
import com.tcs.parcel.dto.ForgotPasswordDto;
import com.tcs.parcel.dto.ResetPasswordDto;
import com.tcs.parcel.entity.User;
import com.tcs.parcel.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UserService userService;

    @PostMapping("/register")
    public ResponseEntity<?> registerCustomer(@Valid @RequestBody CustomerRegistrationDto registrationDto) {
        try {
            User registeredUser = userService.registerCustomer(registrationDto);
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Customer Registration successful");
            response.put("customerId", registeredUser.getCustomerId());
            response.put("customerName", registeredUser.getCustomerName());
            response.put("email", registeredUser.getEmail());
            response.put("mobileNumber", registeredUser.getMobileNumber());

            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginDto loginDto) {
        try {
            LoginResponseDto response = userService.login(loginDto);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", "Invalid credentials"));
        }
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<?> forgotPassword(@Valid @RequestBody ForgotPasswordDto forgotPasswordDto) {
        try {
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Password reset instructions sent to your email");
            response.put("customerId", forgotPasswordDto.getCustomerId());
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(@Valid @RequestBody ResetPasswordDto resetPasswordDto) {
        try {
            boolean success = userService.resetPassword(
                    resetPasswordDto.getCustomerId(),
                    resetPasswordDto.getNewPassword(),
                    resetPasswordDto.getConfirmPassword());

            Map<String, Object> response = new HashMap<>();
            response.put("message", "Password reset successful");
            response.put("customerId", resetPasswordDto.getCustomerId());
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}

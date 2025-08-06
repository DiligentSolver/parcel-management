package com.tcs.parcel.controller;

import com.tcs.parcel.dto.AddFeedbackDto;
import com.tcs.parcel.dto.FeedbackResponseDto;
import com.tcs.parcel.dto.OfficerFeedbackViewDto;
import com.tcs.parcel.entity.Role;
import com.tcs.parcel.entity.User;
import com.tcs.parcel.service.FeedbackService;
import com.tcs.parcel.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/feedback")
public class FeedbackController {

    @Autowired
    private FeedbackService feedbackService;

    @Autowired
    private UserService userService;

    @PostMapping("/add")
    public ResponseEntity<?> addFeedback(@Valid @RequestBody AddFeedbackDto feedbackDto,
            Authentication authentication) {
        // Get the authenticated user
        String email = authentication.getName();
        User customer = userService.findByEmail(email);
        if (customer == null) {
            return ResponseEntity.badRequest().body("Invalid user");
        }

        // Only customers can add feedback
        if (!Role.CUSTOMER.equals(customer.getRole())) {
            return ResponseEntity.badRequest().body("Only customers can provide feedback");
        }

        try {
            FeedbackResponseDto response = feedbackService.addFeedback(feedbackDto, customer);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/my-feedback")
    public ResponseEntity<?> getMyFeedback(Authentication authentication) {
        // Get the authenticated user
        String email = authentication.getName();
        User customer = userService.findByEmail(email);
        if (customer == null) {
            return ResponseEntity.badRequest().body("Invalid user");
        }

        // Only customers can view their feedback
        if (!Role.CUSTOMER.equals(customer.getRole())) {
            return ResponseEntity.badRequest().body("Only customers can view their feedback");
        }

        try {
            List<FeedbackResponseDto> feedbackList = feedbackService.getCustomerFeedback(customer);
            return ResponseEntity.ok(feedbackList);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Failed to retrieve feedback");
        }
    }

    @GetMapping("/officer/all")
    public ResponseEntity<?> getAllDeliveredParcelFeedback(Authentication authentication) {
        // Check if the authenticated user is an officer
        String email = authentication.getName();
        User officer = userService.findByEmail(email);
        if (officer == null || !Role.OFFICER.equals(officer.getRole())) {
            return ResponseEntity.badRequest().body("Only officers can view all feedback");
        }

        try {
            List<OfficerFeedbackViewDto> feedbackList = feedbackService.getAllDeliveredParcelFeedback();
            return ResponseEntity.ok(feedbackList);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Failed to retrieve feedback");
        }
    }
}
package com.tcs.parcel.controller;

import com.tcs.parcel.dto.CustomerDashboardDto;
import com.tcs.parcel.dto.OfficerDashboardDto;
import com.tcs.parcel.entity.Role;
import com.tcs.parcel.entity.User;
import com.tcs.parcel.service.DashboardService;
import com.tcs.parcel.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    @Autowired
    private DashboardService dashboardService;

    @Autowired
    private UserService userService;

    @GetMapping("/customer")
    public ResponseEntity<?> getCustomerDashboard(Authentication authentication) {
        // Get the authenticated user
        String email = authentication.getName();
        User customer = userService.findByEmail(email);
        if (customer == null) {
            return ResponseEntity.badRequest().body("Invalid user");
        }

        // Only customers can access customer dashboard
        if (!Role.CUSTOMER.equals(customer.getRole())) {
            return ResponseEntity.badRequest().body("Only customers can access customer dashboard");
        }

        try {
            CustomerDashboardDto dashboard = dashboardService.getCustomerDashboard(customer);
            return ResponseEntity.ok(dashboard);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Failed to load customer dashboard");
        }
    }

    @GetMapping("/officer")
    public ResponseEntity<?> getOfficerDashboard(Authentication authentication) {
        // Check if the authenticated user is an officer
        String email = authentication.getName();
        User officer = userService.findByEmail(email);
        if (officer == null || !Role.OFFICER.equals(officer.getRole())) {
            return ResponseEntity.badRequest().body("Only officers can access officer dashboard");
        }

        try {
            OfficerDashboardDto dashboard = dashboardService.getOfficerDashboard(officer);
            return ResponseEntity.ok(dashboard);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Failed to load officer dashboard");
        }
    }

    @GetMapping("/home")
    public ResponseEntity<?> getHomeDashboard(Authentication authentication) {
        // Get the authenticated user
        String email = authentication.getName();
        User user = userService.findByEmail(email);
        if (user == null) {
            return ResponseEntity.badRequest().body("Invalid user");
        }

        // Return appropriate dashboard based on user role
        try {
            if (Role.CUSTOMER.equals(user.getRole())) {
                CustomerDashboardDto dashboard = dashboardService.getCustomerDashboard(user);
                return ResponseEntity.ok(dashboard);
            } else if (Role.OFFICER.equals(user.getRole())) {
                OfficerDashboardDto dashboard = dashboardService.getOfficerDashboard(user);
                return ResponseEntity.ok(dashboard);
            } else {
                return ResponseEntity.badRequest().body("Invalid user role");
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Failed to load dashboard");
        }
    }
}
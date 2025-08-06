package com.tcs.parcel.controller;

import com.tcs.parcel.dto.ParcelBookingRequestDto;
import com.tcs.parcel.dto.ParcelBookingResponseDto;
import com.tcs.parcel.dto.OfficerBookingRequestDto;
import com.tcs.parcel.entity.User;
import com.tcs.parcel.entity.Role;
import com.tcs.parcel.service.ParcelBookingService;
import com.tcs.parcel.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;
import com.tcs.parcel.dto.TrackingStatusDto;
import com.tcs.parcel.dto.OfficerTrackingStatusDto;
import com.tcs.parcel.dto.PickupDropUpdateDto;
import com.tcs.parcel.dto.UpdatePickupDropRequestDto;
import com.tcs.parcel.dto.OfficerDeliveryStatusDto;
import com.tcs.parcel.dto.UpdateDeliveryStatusRequestDto;
import com.tcs.parcel.dto.BookingCancellationDto;
import com.tcs.parcel.dto.CancellationResponseDto;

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
        User customer = userService.findByEmail(email);
        if (customer == null) {
            return ResponseEntity.badRequest().body("Invalid user");
        }
        ParcelBookingResponseDto booking = parcelBookingService.createBooking(dto, customer);
        return ResponseEntity.ok(booking);
    }

    @PostMapping("/officer/book")
    public ResponseEntity<?> bookParcelForCustomer(@Valid @RequestBody OfficerBookingRequestDto dto,
            Authentication authentication) {
        // Check if the authenticated user is an officer
        String email = authentication.getName();
        User officer = userService.findByEmail(email);
        if (officer == null || !Role.OFFICER.equals(officer.getRole())) {
            return ResponseEntity.badRequest().body("Only officers can book parcels for customers");
        }

        try {
            // Convert OfficerBookingRequestDto to ParcelBookingRequestDto
            ParcelBookingRequestDto bookingDto = new ParcelBookingRequestDto();
            bookingDto.setReceiverName(dto.getReceiverName());
            bookingDto.setReceiverAddress(dto.getReceiverAddress());
            bookingDto.setReceiverPin(dto.getReceiverPin());
            bookingDto.setReceiverMobile(dto.getReceiverMobile());
            bookingDto.setParcelWeightInGram(dto.getParcelWeightInGram());
            bookingDto.setParcelContentsDescription(dto.getParcelContentsDescription());
            bookingDto.setParcelDeliveryType(dto.getParcelDeliveryType());
            bookingDto.setParcelPackingPreference(dto.getParcelPackingPreference());
            bookingDto.setParcelPickupTime(dto.getParcelPickupTime());
            bookingDto.setParcelDropoffTime(dto.getParcelDropoffTime());

            ParcelBookingResponseDto booking = parcelBookingService.createBookingForWalkInCustomer(bookingDto,
                    dto, officer);
            return ResponseEntity.ok(booking);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/bookings")
    public ResponseEntity<?> getAllBookings(Authentication authentication) {
        String email = authentication.getName();
        User user = userService.findByEmail(email);
        if (user == null) {
            return ResponseEntity.badRequest().body("Invalid user");
        }

        // Only officers can see all bookings
        if (!Role.OFFICER.equals(user.getRole())) {
            return ResponseEntity.badRequest().body("Only officers can view all bookings");
        }

        List<ParcelBookingResponseDto> bookings = parcelBookingService.getAllBookings();
        return ResponseEntity.ok(bookings);
    }

    @GetMapping("/bookings/my")
    public ResponseEntity<?> getMyBookings(Authentication authentication) {
        String email = authentication.getName();
        User user = userService.findByEmail(email);
        if (user == null) {
            return ResponseEntity.badRequest().body("Invalid user");
        }

        // Customers can only see their own bookings
        if (!Role.CUSTOMER.equals(user.getRole())) {
            return ResponseEntity.badRequest().body("Only customers can view their own bookings");
        }

        List<ParcelBookingResponseDto> bookings = parcelBookingService.getBookingsByCustomer(user.getId());
        return ResponseEntity.ok(bookings);
    }

    @GetMapping("/bookings/{id}")
    public ResponseEntity<?> getBookingById(@PathVariable Long id, Authentication authentication) {
        String email = authentication.getName();
        User user = userService.findByEmail(email);
        if (user == null) {
            return ResponseEntity.badRequest().body("Invalid user");
        }

        try {
            ParcelBookingResponseDto booking = parcelBookingService.getBookingById(id);

            // Officers can access any booking, customers can only access their own
            if (Role.CUSTOMER.equals(user.getRole())) {
                // Check if the booking belongs to this customer
                if (booking.getCustomer() == null || !user.getId().equals(booking.getCustomer().getId())) {
                    return ResponseEntity.badRequest().body("You can only access your own bookings");
                }
            }

            return ResponseEntity.ok(booking);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/bookings/booking-id/{bookingId}")
    public ResponseEntity<?> getBookingByBookingId(@PathVariable String bookingId, Authentication authentication) {
        String email = authentication.getName();
        User user = userService.findByEmail(email);
        if (user == null) {
            return ResponseEntity.badRequest().body("Invalid user");
        }

        try {
            ParcelBookingResponseDto booking = parcelBookingService.getBookingByBookingId(bookingId);

            // Officers can access any booking, customers can only access their own
            if (Role.CUSTOMER.equals(user.getRole())) {
                // Check if the booking belongs to this customer
                if (booking.getCustomer() == null || !user.getId().equals(booking.getCustomer().getId())) {
                    return ResponseEntity.badRequest().body("You can only access your own bookings");
                }
            }

            return ResponseEntity.ok(booking);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/officer/customer/{customerId}")
    public ResponseEntity<?> getCustomerInfo(@PathVariable String customerId, Authentication authentication) {
        // Check if the authenticated user is an officer
        String email = authentication.getName();
        User officer = userService.findByEmail(email);
        if (officer == null || !Role.OFFICER.equals(officer.getRole())) {
            return ResponseEntity.badRequest().body("Only officers can access customer information");
        }

        User customer = userService.findByCustomerId(customerId);
        if (customer == null) {
            return ResponseEntity.notFound().build();
        }

        // Return customer info without sensitive data
        ParcelBookingResponseDto.CustomerInfoDto customerInfo = new ParcelBookingResponseDto.CustomerInfoDto();
        customerInfo.setId(customer.getId());
        customerInfo.setCustomerId(customer.getCustomerId());
        customerInfo.setCustomerName(customer.getCustomerName());
        customerInfo.setEmail(customer.getEmail());
        customerInfo.setMobileNumber(customer.getMobileNumber());
        customerInfo.setAddress(customer.getAddress());

        return ResponseEntity.ok(customerInfo);
    }

    @GetMapping("/officer/customers")
    public ResponseEntity<?> getAllCustomers(Authentication authentication) {
        // Check if the authenticated user is an officer
        String email = authentication.getName();
        User officer = userService.findByEmail(email);
        if (officer == null || !Role.OFFICER.equals(officer.getRole())) {
            return ResponseEntity.badRequest().body("Only officers can access customer information");
        }

        List<User> customers = userService.getAllCustomers();
        List<ParcelBookingResponseDto.CustomerInfoDto> customerInfos = customers.stream()
                .map(customer -> {
                    ParcelBookingResponseDto.CustomerInfoDto customerInfo = new ParcelBookingResponseDto.CustomerInfoDto();
                    customerInfo.setId(customer.getId());
                    customerInfo.setCustomerId(customer.getCustomerId());
                    customerInfo.setCustomerName(customer.getCustomerName());
                    customerInfo.setEmail(customer.getEmail());
                    customerInfo.setMobileNumber(customer.getMobileNumber());
                    customerInfo.setAddress(customer.getAddress());
                    return customerInfo;
                })
                .collect(Collectors.toList());

        return ResponseEntity.ok(customerInfos);
    }

    @GetMapping("/track/{bookingId}")
    public ResponseEntity<?> trackParcelStatus(@PathVariable String bookingId, Authentication authentication) {
        String email = authentication.getName();
        User user = userService.findByEmail(email);
        if (user == null) {
            return ResponseEntity.badRequest().body("Invalid user");
        }

        // Only customers can track their own parcels
        if (!Role.CUSTOMER.equals(user.getRole())) {
            return ResponseEntity.badRequest().body("Only customers can track their parcels");
        }

        try {
            TrackingStatusDto trackingStatus = parcelBookingService.getTrackingStatus(bookingId, user);
            return ResponseEntity.ok(trackingStatus);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/track/public/{bookingId}")
    public ResponseEntity<?> trackParcelStatusPublic(@PathVariable String bookingId,
            @RequestParam String customerId) {
        try {
            TrackingStatusDto trackingStatus = parcelBookingService.getTrackingStatusByCustomerId(bookingId,
                    customerId);
            return ResponseEntity.ok(trackingStatus);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/officer/track/{bookingId}")
    public ResponseEntity<?> trackParcelStatusAsOfficer(@PathVariable String bookingId, Authentication authentication) {
        // Check if the authenticated user is an officer
        String email = authentication.getName();
        User officer = userService.findByEmail(email);
        if (officer == null || !Role.OFFICER.equals(officer.getRole())) {
            return ResponseEntity.badRequest().body("Only officers can access this tracking feature");
        }

        try {
            OfficerTrackingStatusDto trackingStatus = parcelBookingService.getOfficerTrackingStatus(bookingId);
            return ResponseEntity.ok(trackingStatus);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/officer/pickup-drop/{bookingId}")
    public ResponseEntity<?> getPickupDropUpdateInfo(@PathVariable String bookingId, Authentication authentication) {
        // Check if the authenticated user is an officer
        String email = authentication.getName();
        User officer = userService.findByEmail(email);
        if (officer == null || !Role.OFFICER.equals(officer.getRole())) {
            return ResponseEntity.badRequest().body("Only officers can access pickup and drop update feature");
        }

        try {
            PickupDropUpdateDto updateInfo = parcelBookingService.getPickupDropUpdateInfo(bookingId);
            return ResponseEntity.ok(updateInfo);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/officer/pickup-drop/{bookingId}")
    public ResponseEntity<?> updatePickupDropTimes(@PathVariable String bookingId,
            @Valid @RequestBody UpdatePickupDropRequestDto updateRequest, Authentication authentication) {
        // Check if the authenticated user is an officer
        String email = authentication.getName();
        User officer = userService.findByEmail(email);
        if (officer == null || !Role.OFFICER.equals(officer.getRole())) {
            return ResponseEntity.badRequest().body("Only officers can update pickup and drop times");
        }

        try {
            PickupDropUpdateDto updatedInfo = parcelBookingService.updatePickupDropTimes(
                    bookingId,
                    updateRequest.getNewPickupTime(),
                    updateRequest.getNewDropoffTime());

            return ResponseEntity.ok(updatedInfo);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/officer/delivery-status/{bookingId}")
    public ResponseEntity<?> getOfficerDeliveryStatus(@PathVariable String bookingId, Authentication authentication) {
        // Check if the authenticated user is an officer
        String email = authentication.getName();
        User officer = userService.findByEmail(email);
        if (officer == null || !Role.OFFICER.equals(officer.getRole())) {
            return ResponseEntity.badRequest().body("Only officers can access delivery status update feature");
        }

        try {
            OfficerDeliveryStatusDto statusInfo = parcelBookingService.getOfficerDeliveryStatusInfo(bookingId);
            return ResponseEntity.ok(statusInfo);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/officer/delivery-status/{bookingId}")
    public ResponseEntity<?> updateOfficerDeliveryStatus(@PathVariable String bookingId,
            @Valid @RequestBody UpdateDeliveryStatusRequestDto updateRequest, Authentication authentication) {
        // Check if the authenticated user is an officer
        String email = authentication.getName();
        User officer = userService.findByEmail(email);
        if (officer == null || !Role.OFFICER.equals(officer.getRole())) {
            return ResponseEntity.badRequest().body("Only officers can update delivery status");
        }

        try {
            OfficerDeliveryStatusDto updatedStatus = parcelBookingService.updateParcelDeliveryStatus(
                    bookingId,
                    updateRequest.getNewParcelStatus());

            return ResponseEntity.ok(updatedStatus);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/cancel")
    public ResponseEntity<?> cancelBookingAsCustomer(@Valid @RequestBody BookingCancellationDto cancellationDto,
            Authentication authentication) {
        // Get the authenticated user
        String email = authentication.getName();
        User customer = userService.findByEmail(email);
        if (customer == null) {
            return ResponseEntity.badRequest().body("Invalid user");
        }

        // Only customers can cancel their own bookings
        if (!Role.CUSTOMER.equals(customer.getRole())) {
            return ResponseEntity.badRequest().body("Only customers can cancel their bookings");
        }

        try {
            CancellationResponseDto response = parcelBookingService.cancelBookingAsCustomer(
                    cancellationDto.getBookingId(), customer);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/officer/cancel")
    public ResponseEntity<?> cancelBookingAsOfficer(@Valid @RequestBody BookingCancellationDto cancellationDto,
            Authentication authentication) {
        // Check if the authenticated user is an officer
        String email = authentication.getName();
        User officer = userService.findByEmail(email);
        if (officer == null || !Role.OFFICER.equals(officer.getRole())) {
            return ResponseEntity.badRequest().body("Only officers can cancel bookings");
        }

        try {
            CancellationResponseDto response = parcelBookingService.cancelBookingAsOfficer(
                    cancellationDto.getBookingId(), officer);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
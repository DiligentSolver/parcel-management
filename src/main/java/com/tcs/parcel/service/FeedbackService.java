package com.tcs.parcel.service;

import com.tcs.parcel.dto.AddFeedbackDto;
import com.tcs.parcel.dto.FeedbackResponseDto;
import com.tcs.parcel.dto.OfficerFeedbackViewDto;
import com.tcs.parcel.entity.Feedback;
import com.tcs.parcel.entity.ParcelBooking;
import com.tcs.parcel.entity.User;
import com.tcs.parcel.repository.FeedbackRepository;
import com.tcs.parcel.repository.ParcelBookingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class FeedbackService {

    @Autowired
    private FeedbackRepository feedbackRepository;

    @Autowired
    private ParcelBookingRepository parcelBookingRepository;

    public FeedbackResponseDto addFeedback(AddFeedbackDto feedbackDto, User customer) {
        // Find the booking
        ParcelBooking booking = parcelBookingRepository.findByBookingId(feedbackDto.getBookingId())
                .orElseThrow(
                        () -> new IllegalArgumentException("Booking not found with ID: " + feedbackDto.getBookingId()));

        // Check if booking belongs to the customer
        if (booking.getCustomer() == null || !booking.getCustomer().getId().equals(customer.getId())) {
            throw new IllegalArgumentException("You can only provide feedback for your own bookings");
        }

        // Check if parcel is delivered
        if (booking.getParcelStatus() != ParcelBooking.ParcelStatus.DELIVERED) {
            throw new IllegalArgumentException("Feedback can only be provided for delivered parcels");
        }

        // Check if feedback already exists
        if (feedbackRepository.existsByBookingAndCustomer(booking, customer)) {
            throw new IllegalArgumentException("Feedback has already been provided for this booking");
        }

        // Create and save feedback
        Feedback feedback = new Feedback();
        feedback.setBooking(booking);
        feedback.setCustomer(customer);
        feedback.setRating(feedbackDto.getRating());
        feedback.setFeedbackDescription(feedbackDto.getFeedbackDescription());

        Feedback savedFeedback = feedbackRepository.save(feedback);
        return convertToFeedbackResponseDto(savedFeedback);
    }

    public List<FeedbackResponseDto> getCustomerFeedback(User customer) {
        List<Feedback> feedbackList = feedbackRepository.findByCustomer(customer);
        return feedbackList.stream()
                .map(this::convertToFeedbackResponseDto)
                .collect(Collectors.toList());
    }

    public List<OfficerFeedbackViewDto> getAllDeliveredParcelFeedback() {
        List<Feedback> feedbackList = feedbackRepository.findAllDeliveredParcelFeedback();
        return feedbackList.stream()
                .map(this::convertToOfficerFeedbackViewDto)
                .collect(Collectors.toList());
    }

    private FeedbackResponseDto convertToFeedbackResponseDto(Feedback feedback) {
        FeedbackResponseDto dto = new FeedbackResponseDto();
        dto.setId(feedback.getId());
        dto.setBookingId(feedback.getBooking().getBookingId());
        dto.setCustomerName(feedback.getCustomer().getCustomerName());
        dto.setCustomerEmail(feedback.getCustomer().getEmail());
        dto.setRating(feedback.getRating());
        dto.setFeedbackDescription(feedback.getFeedbackDescription());
        dto.setFeedbackDate(feedback.getFeedbackDate());

        // Additional booking details
        dto.setReceiverName(feedback.getBooking().getReceiverName());
        dto.setReceiverAddress(feedback.getBooking().getReceiverAddress());
        dto.setDeliveryDate(feedback.getBooking().getParcelDropoffTime());

        return dto;
    }

    private OfficerFeedbackViewDto convertToOfficerFeedbackViewDto(Feedback feedback) {
        OfficerFeedbackViewDto dto = new OfficerFeedbackViewDto();
        dto.setOrderId(feedback.getBooking().getBookingId());
        dto.setCustomerName(feedback.getCustomer().getCustomerName());
        dto.setFeedbackDescription(feedback.getFeedbackDescription());
        dto.setRating(feedback.getRating());
        dto.setDateAndTime(feedback.getFeedbackDate());
        return dto;
    }
}
package com.tcs.parcel.dto;

import lombok.Data;
import java.util.List;

@Data
public class CustomerDashboardDto {
    // Welcome Information
    private String welcomeMessage;
    private String customerName;
    private String customerEmail;
    private String customerId;
    private String mobileNumber;

    // Dashboard Statistics
    private DashboardStats stats;

    // Recent Bookings
    private List<RecentBookingDto> recentBookings;

    // Quick Actions
    private List<QuickActionDto> quickActions;

    @Data
    public static class DashboardStats {
        private int totalBookings;
        private int activeBookings;
        private int completedBookings;
        private int pendingPayments;
        private double totalSpent;
        private int feedbackCount;
    }

    @Data
    public static class RecentBookingDto {
        private String bookingId;
        private String receiverName;
        private String receiverAddress;
        private String parcelStatus;
        private double serviceCost;
        private String pickupTime;
        private String dropoffTime;
        private boolean hasPayment;
        private boolean canProvideFeedback;
    }

    @Data
    public static class QuickActionDto {
        private String actionName;
        private String actionDescription;
        private String actionUrl;
        private String iconClass;
        private boolean isEnabled;
    }
}
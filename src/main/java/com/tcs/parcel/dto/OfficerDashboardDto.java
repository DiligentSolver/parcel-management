package com.tcs.parcel.dto;

import lombok.Data;
import java.util.List;

@Data
public class OfficerDashboardDto {
    // Welcome Information
    private String welcomeMessage;
    private String officerName;
    private String officerEmail;
    private String officerId;
    private String mobileNumber;

    // System Statistics
    private SystemStats stats;

    // Recent Activities
    private List<RecentActivityDto> recentActivities;

    // Management Actions
    private List<ManagementActionDto> managementActions;

    // Quick Overview
    private QuickOverviewDto quickOverview;

    @Data
    public static class SystemStats {
        private int totalCustomers;
        private int totalBookings;
        private int activeBookings;
        private int pendingPickups;
        private int inTransitBookings;
        private int deliveredBookings;
        private int cancelledBookings;
        private double totalRevenue;
        private int totalFeedback;
        private double averageRating;
    }

    @Data
    public static class RecentActivityDto {
        private String activityType;
        private String description;
        private String bookingId;
        private String customerName;
        private String timestamp;
        private String status;
    }

    @Data
    public static class ManagementActionDto {
        private String actionName;
        private String actionDescription;
        private String actionUrl;
        private String iconClass;
        private boolean isEnabled;
        private int count;
    }

    @Data
    public static class QuickOverviewDto {
        private int todayBookings;
        private int todayDeliveries;
        private int todayPickups;
        private double todayRevenue;
        private int pendingActions;
        private int urgentBookings;
    }
}
package com.tcs.parcel.service;

import com.tcs.parcel.dto.CustomerDashboardDto;
import com.tcs.parcel.dto.OfficerDashboardDto;
import com.tcs.parcel.entity.ParcelBooking;
import com.tcs.parcel.entity.Payment;
import com.tcs.parcel.entity.User;
import com.tcs.parcel.repository.ParcelBookingRepository;
import com.tcs.parcel.repository.PaymentRepository;
import com.tcs.parcel.repository.UserRepository;
import com.tcs.parcel.repository.FeedbackRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class DashboardService {

        @Autowired
        private ParcelBookingRepository parcelBookingRepository;

        @Autowired
        private PaymentRepository paymentRepository;

        @Autowired
        private UserRepository userRepository;

        @Autowired
        private FeedbackRepository feedbackRepository;

        public CustomerDashboardDto getCustomerDashboard(User customer) {
                CustomerDashboardDto dashboard = new CustomerDashboardDto();

                // Welcome Information
                dashboard.setWelcomeMessage("Welcome back, " + customer.getCustomerName() + "!");
                dashboard.setCustomerName(customer.getCustomerName());
                dashboard.setCustomerEmail(customer.getEmail());
                dashboard.setCustomerId(customer.getCustomerId());
                dashboard.setMobileNumber(customer.getMobileNumber());

                // Dashboard Statistics
                dashboard.setStats(calculateCustomerStats(customer));

                // Recent Bookings
                dashboard.setRecentBookings(getRecentBookings(customer));

                // Quick Actions
                dashboard.setQuickActions(getCustomerQuickActions(customer));

                return dashboard;
        }

        public OfficerDashboardDto getOfficerDashboard(User officer) {
                OfficerDashboardDto dashboard = new OfficerDashboardDto();

                // Welcome Information
                dashboard.setWelcomeMessage("Welcome, " + officer.getCustomerName() + "!");
                dashboard.setOfficerName(officer.getCustomerName());
                dashboard.setOfficerEmail(officer.getEmail());
                dashboard.setOfficerId(officer.getCustomerId());
                dashboard.setMobileNumber(officer.getMobileNumber());

                // System Statistics
                dashboard.setStats(calculateSystemStats());

                // Recent Activities
                dashboard.setRecentActivities(getRecentActivities());

                // Management Actions
                dashboard.setManagementActions(getManagementActions());

                // Quick Overview
                dashboard.setQuickOverview(getQuickOverview());

                return dashboard;
        }

        private CustomerDashboardDto.DashboardStats calculateCustomerStats(User customer) {
                List<ParcelBooking> customerBookings = parcelBookingRepository.findByCustomerId(customer.getId());

                CustomerDashboardDto.DashboardStats stats = new CustomerDashboardDto.DashboardStats();
                stats.setTotalBookings(customerBookings.size());
                stats.setActiveBookings((int) customerBookings.stream()
                                .filter(booking -> booking.getParcelStatus() != ParcelBooking.ParcelStatus.DELIVERED
                                                && booking.getParcelStatus() != ParcelBooking.ParcelStatus.CANCELLED)
                                .count());
                stats.setCompletedBookings((int) customerBookings.stream()
                                .filter(booking -> booking.getParcelStatus() == ParcelBooking.ParcelStatus.DELIVERED)
                                .count());
                stats.setPendingPayments((int) customerBookings.stream()
                                .filter(booking -> booking.getParcelStatus() == ParcelBooking.ParcelStatus.NEW)
                                .count());
                stats.setTotalSpent(customerBookings.stream()
                                .mapToDouble(ParcelBooking::getParcelServiceCost)
                                .sum());
                stats.setFeedbackCount((int) feedbackRepository.findByCustomer(customer).size());

                return stats;
        }

        private OfficerDashboardDto.SystemStats calculateSystemStats() {
                List<ParcelBooking> allBookings = parcelBookingRepository.findAll();
                List<User> allCustomers = userRepository.findByRole(com.tcs.parcel.entity.Role.CUSTOMER);

                OfficerDashboardDto.SystemStats stats = new OfficerDashboardDto.SystemStats();
                stats.setTotalCustomers(allCustomers.size());
                stats.setTotalBookings(allBookings.size());
                stats.setActiveBookings((int) allBookings.stream()
                                .filter(booking -> booking.getParcelStatus() != ParcelBooking.ParcelStatus.DELIVERED
                                                && booking.getParcelStatus() != ParcelBooking.ParcelStatus.CANCELLED)
                                .count());
                stats.setPendingPickups((int) allBookings.stream()
                                .filter(booking -> booking.getParcelStatus() == ParcelBooking.ParcelStatus.NEW)
                                .count());
                stats.setInTransitBookings((int) allBookings.stream()
                                .filter(booking -> booking.getParcelStatus() == ParcelBooking.ParcelStatus.IN_TRANSIT)
                                .count());
                stats.setDeliveredBookings((int) allBookings.stream()
                                .filter(booking -> booking.getParcelStatus() == ParcelBooking.ParcelStatus.DELIVERED)
                                .count());
                stats.setCancelledBookings((int) allBookings.stream()
                                .filter(booking -> booking.getParcelStatus() == ParcelBooking.ParcelStatus.CANCELLED)
                                .count());
                stats.setTotalRevenue(allBookings.stream()
                                .mapToDouble(ParcelBooking::getParcelServiceCost)
                                .sum());
                stats.setTotalFeedback(feedbackRepository.findAllDeliveredParcelFeedback().size());

                // Calculate average rating
                List<com.tcs.parcel.entity.Feedback> allFeedback = feedbackRepository.findAllDeliveredParcelFeedback();
                if (!allFeedback.isEmpty()) {
                        double avgRating = allFeedback.stream()
                                        .mapToInt(com.tcs.parcel.entity.Feedback::getRating)
                                        .average()
                                        .orElse(0.0);
                        stats.setAverageRating(Math.round(avgRating * 10.0) / 10.0);
                } else {
                        stats.setAverageRating(0.0);
                }

                return stats;
        }

        private List<CustomerDashboardDto.RecentBookingDto> getRecentBookings(User customer) {
                List<ParcelBooking> customerBookings = parcelBookingRepository.findByCustomerId(customer.getId());

                return customerBookings.stream()
                                .sorted((b1, b2) -> b2.getParcelPickupTime().compareTo(b1.getParcelPickupTime()))
                                .limit(5)
                                .map(this::convertToRecentBookingDto)
                                .collect(Collectors.toList());
        }

        private CustomerDashboardDto.RecentBookingDto convertToRecentBookingDto(ParcelBooking booking) {
                CustomerDashboardDto.RecentBookingDto dto = new CustomerDashboardDto.RecentBookingDto();
                dto.setBookingId(booking.getBookingId());
                dto.setReceiverName(booking.getReceiverName());
                dto.setReceiverAddress(booking.getReceiverAddress());
                dto.setParcelStatus(booking.getParcelStatus() != null ? booking.getParcelStatus().name() : "PENDING");
                dto.setServiceCost(booking.getParcelServiceCost());
                dto.setPickupTime(
                                booking.getParcelPickupTime().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")));
                dto.setDropoffTime(
                                booking.getParcelDropoffTime().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")));

                // Check if payment exists
                dto.setHasPayment(paymentRepository.findByBooking(booking).isPresent());

                // Check if feedback can be provided (delivered and no feedback exists)
                dto.setCanProvideFeedback(booking.getParcelStatus() == ParcelBooking.ParcelStatus.DELIVERED
                                && !feedbackRepository.existsByBookingAndCustomer(booking, booking.getCustomer()));

                return dto;
        }

        private List<CustomerDashboardDto.QuickActionDto> getCustomerQuickActions(User customer) {
                List<CustomerDashboardDto.QuickActionDto> actions = List.of(
                                createQuickAction("New Booking", "Book a new parcel", "/booking", "fas fa-plus", true),
                                createQuickAction("Track Parcel", "Track your parcel status", "/tracking",
                                                "fas fa-search", true),
                                createQuickAction("My Bookings", "View all your bookings", "/my-bookings",
                                                "fas fa-list", true),
                                createQuickAction("Payment", "Make payment for bookings", "/payment",
                                                "fas fa-credit-card", true),
                                createQuickAction("Feedback", "Provide feedback for delivered parcels", "/feedback",
                                                "fas fa-star",
                                                true),
                                createQuickAction("Support", "Contact customer support", "/support", "fas fa-headset",
                                                true));

                return actions;
        }

        private List<OfficerDashboardDto.RecentActivityDto> getRecentActivities() {
                List<ParcelBooking> recentBookings = parcelBookingRepository.findAll().stream()
                                .sorted((b1, b2) -> b2.getParcelPickupTime().compareTo(b1.getParcelPickupTime()))
                                .limit(10)
                                .collect(Collectors.toList());

                return recentBookings.stream()
                                .map(this::convertToRecentActivityDto)
                                .collect(Collectors.toList());
        }

        private OfficerDashboardDto.RecentActivityDto convertToRecentActivityDto(ParcelBooking booking) {
                OfficerDashboardDto.RecentActivityDto dto = new OfficerDashboardDto.RecentActivityDto();
                dto.setActivityType("BOOKING");
                dto.setDescription("New booking created by "
                                + (booking.getCustomer() != null ? booking.getCustomer().getCustomerName()
                                                : "Unknown"));
                dto.setBookingId(booking.getBookingId());
                dto.setCustomerName(
                                booking.getCustomer() != null ? booking.getCustomer().getCustomerName() : "Unknown");
                dto.setTimestamp(booking.getParcelPickupTime().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")));
                dto.setStatus(booking.getParcelStatus() != null ? booking.getParcelStatus().name() : "PENDING");
                return dto;
        }

        private List<OfficerDashboardDto.ManagementActionDto> getManagementActions() {
                List<ParcelBooking> allBookings = parcelBookingRepository.findAll();

                return List.of(
                                createManagementAction("View All Bookings", "Manage all parcel bookings",
                                                "/officer/bookings",
                                                "fas fa-list", true, allBookings.size()),
                                createManagementAction("Track Parcels", "Track parcel status", "/officer/tracking",
                                                "fas fa-search",
                                                true, 0),
                                createManagementAction("Delivery Status", "Update delivery status",
                                                "/officer/delivery-status",
                                                "fas fa-truck", true,
                                                (int) allBookings.stream()
                                                                .filter(b -> b.getParcelStatus() != ParcelBooking.ParcelStatus.DELIVERED)
                                                                .count()),
                                createManagementAction("Pickup Scheduling", "Schedule parcel pickups",
                                                "/officer/pickup-scheduling",
                                                "fas fa-calendar", true,
                                                (int) allBookings.stream().filter(b -> b
                                                                .getParcelStatus() == ParcelBooking.ParcelStatus.NEW)
                                                                .count()),
                                createManagementAction("Customer Management", "Manage customer information",
                                                "/officer/customers",
                                                "fas fa-users", true,
                                                userRepository.findByRole(com.tcs.parcel.entity.Role.CUSTOMER).size()),
                                createManagementAction("Feedback Review", "Review customer feedback",
                                                "/officer/feedback",
                                                "fas fa-star", true,
                                                feedbackRepository.findAllDeliveredParcelFeedback().size()));
        }

        private OfficerDashboardDto.QuickOverviewDto getQuickOverview() {
                LocalDateTime today = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0);
                LocalDateTime tomorrow = today.plusDays(1);

                List<ParcelBooking> allBookings = parcelBookingRepository.findAll();

                OfficerDashboardDto.QuickOverviewDto overview = new OfficerDashboardDto.QuickOverviewDto();
                overview.setTodayBookings((int) allBookings.stream()
                                .filter(booking -> booking.getParcelPickupTime().isAfter(today)
                                                && booking.getParcelPickupTime().isBefore(tomorrow))
                                .count());
                overview.setTodayDeliveries((int) allBookings.stream()
                                .filter(booking -> booking.getParcelStatus() == ParcelBooking.ParcelStatus.DELIVERED
                                                && booking.getParcelDropoffTime().isAfter(today)
                                                && booking.getParcelDropoffTime().isBefore(tomorrow))
                                .count());
                overview.setTodayPickups((int) allBookings.stream()
                                .filter(booking -> booking.getParcelStatus() == ParcelBooking.ParcelStatus.PICKED_UP
                                                && booking.getParcelPickupTime().isAfter(today)
                                                && booking.getParcelPickupTime().isBefore(tomorrow))
                                .count());
                overview.setTodayRevenue(allBookings.stream()
                                .filter(booking -> booking.getParcelPickupTime().isAfter(today)
                                                && booking.getParcelPickupTime().isBefore(tomorrow))
                                .mapToDouble(ParcelBooking::getParcelServiceCost)
                                .sum());
                overview.setPendingActions((int) allBookings.stream()
                                .filter(booking -> booking.getParcelStatus() == ParcelBooking.ParcelStatus.NEW)
                                .count());
                overview.setUrgentBookings((int) allBookings.stream()
                                .filter(booking -> booking.getParcelStatus() == ParcelBooking.ParcelStatus.IN_TRANSIT)
                                .count());

                return overview;
        }

        private CustomerDashboardDto.QuickActionDto createQuickAction(String name, String description, String url,
                        String iconClass, boolean enabled) {
                CustomerDashboardDto.QuickActionDto action = new CustomerDashboardDto.QuickActionDto();
                action.setActionName(name);
                action.setActionDescription(description);
                action.setActionUrl(url);
                action.setIconClass(iconClass);
                action.setEnabled(enabled);
                return action;
        }

        private OfficerDashboardDto.ManagementActionDto createManagementAction(String name, String description,
                        String url,
                        String iconClass, boolean enabled, int count) {
                OfficerDashboardDto.ManagementActionDto action = new OfficerDashboardDto.ManagementActionDto();
                action.setActionName(name);
                action.setActionDescription(description);
                action.setActionUrl(url);
                action.setIconClass(iconClass);
                action.setEnabled(enabled);
                action.setCount(count);
                return action;
        }
}
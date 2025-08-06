package com.tcs.parcel.service;

import com.tcs.parcel.dto.ParcelBookingRequestDto;
import com.tcs.parcel.dto.ParcelBookingResponseDto;
import com.tcs.parcel.entity.ParcelBooking;
import com.tcs.parcel.entity.User;
import com.tcs.parcel.repository.ParcelBookingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;
import com.tcs.parcel.dto.TrackingStatusDto;
import com.tcs.parcel.dto.OfficerTrackingStatusDto;
import com.tcs.parcel.dto.PickupDropUpdateDto;
import com.tcs.parcel.dto.OfficerDeliveryStatusDto;
import com.tcs.parcel.dto.CancellationResponseDto;

@Service
public class ParcelBookingService {
    private static final double BASE_RATE = 50.0;
    private static final double WEIGHT_RATE = 0.02; // per gram
    private static final double TAX_RATE = 0.18; // 18%

    @Autowired
    private ParcelBookingRepository parcelBookingRepository;

    @Autowired
    private UserService userService;

    public double calculateCost(int weightInGram, String deliveryType, String packingPreference) {
        double deliveryCharge = "EXPRESS".equalsIgnoreCase(deliveryType) ? 30.0 : 10.0;
        double packingCharge = "SPECIAL".equalsIgnoreCase(packingPreference) ? 20.0 : 0.0;
        double weightCharge = weightInGram * WEIGHT_RATE;
        double subtotal = BASE_RATE + weightCharge + deliveryCharge + packingCharge;
        return subtotal * (1 + TAX_RATE);
    }

    public ParcelBookingResponseDto createBooking(ParcelBookingRequestDto dto, User customer) {
        ParcelBooking booking = new ParcelBooking();
        booking.setBookingId(generateUniqueBookingId());
        booking.setReceiverName(dto.getReceiverName());
        booking.setReceiverAddress(dto.getReceiverAddress());
        booking.setReceiverPin(dto.getReceiverPin());
        booking.setReceiverMobile(dto.getReceiverMobile());
        booking.setParcelWeightInGram(dto.getParcelWeightInGram());
        booking.setParcelContentsDescription(dto.getParcelContentsDescription());
        booking.setParcelDeliveryType(dto.getParcelDeliveryType());
        booking.setParcelPackingPreference(dto.getParcelPackingPreference());
        booking.setParcelPickupTime(dto.getParcelPickupTime());
        booking.setParcelDropoffTime(dto.getParcelDropoffTime());
        double cost = calculateCost(dto.getParcelWeightInGram(), dto.getParcelDeliveryType(),
                dto.getParcelPackingPreference());
        booking.setParcelServiceCost(cost);
        booking.setCustomer(customer);
        booking.setBookedBy(ParcelBooking.BookingSource.CUSTOMER);
        booking.setBookedByUser(customer);
        booking.setParcelStatus(ParcelBooking.ParcelStatus.NEW); // Default status for customer booking

        ParcelBooking savedBooking = parcelBookingRepository.save(booking);
        return convertToResponseDto(savedBooking);
    }

    public ParcelBookingResponseDto createBookingForCustomer(ParcelBookingRequestDto dto, String customerId,
            User officer) {
        User customer = userService.findByCustomerId(customerId);
        if (customer == null) {
            throw new IllegalArgumentException("Customer not found with ID: " + customerId);
        }

        ParcelBooking booking = new ParcelBooking();
        booking.setBookingId(generateUniqueBookingId());
        booking.setReceiverName(dto.getReceiverName());
        booking.setReceiverAddress(dto.getReceiverAddress());
        booking.setReceiverPin(dto.getReceiverPin());
        booking.setReceiverMobile(dto.getReceiverMobile());
        booking.setParcelWeightInGram(dto.getParcelWeightInGram());
        booking.setParcelContentsDescription(dto.getParcelContentsDescription());
        booking.setParcelDeliveryType(dto.getParcelDeliveryType());
        booking.setParcelPackingPreference(dto.getParcelPackingPreference());
        booking.setParcelPickupTime(dto.getParcelPickupTime());
        booking.setParcelDropoffTime(dto.getParcelDropoffTime());
        double cost = calculateCost(dto.getParcelWeightInGram(), dto.getParcelDeliveryType(),
                dto.getParcelPackingPreference());
        booking.setParcelServiceCost(cost);
        booking.setCustomer(customer);
        booking.setBookedBy(ParcelBooking.BookingSource.OFFICER);
        booking.setBookedByUser(officer);
        booking.setParcelStatus(ParcelBooking.ParcelStatus.NEW); // Default status for officer booking

        ParcelBooking savedBooking = parcelBookingRepository.save(booking);
        return convertToResponseDto(savedBooking);
    }

    public ParcelBookingResponseDto createBookingForWalkInCustomer(ParcelBookingRequestDto dto,
            com.tcs.parcel.dto.OfficerBookingRequestDto officerDto, User officer) {

        // Create new customer account for walk-in customer
        User customer = userService.createCustomerFromOfficerBooking(
                officerDto.getCustomerName(),
                officerDto.getCustomerEmail(),
                officerDto.getCustomerMobile(),
                officerDto.getCustomerAddress());

        ParcelBooking booking = new ParcelBooking();
        booking.setBookingId(generateUniqueBookingId());
        booking.setReceiverName(dto.getReceiverName());
        booking.setReceiverAddress(dto.getReceiverAddress());
        booking.setReceiverPin(dto.getReceiverPin());
        booking.setReceiverMobile(dto.getReceiverMobile());
        booking.setParcelWeightInGram(dto.getParcelWeightInGram());
        booking.setParcelContentsDescription(dto.getParcelContentsDescription());
        booking.setParcelDeliveryType(dto.getParcelDeliveryType());
        booking.setParcelPackingPreference(dto.getParcelPackingPreference());
        booking.setParcelPickupTime(dto.getParcelPickupTime());
        booking.setParcelDropoffTime(dto.getParcelDropoffTime());
        double cost = calculateCost(dto.getParcelWeightInGram(), dto.getParcelDeliveryType(),
                dto.getParcelPackingPreference());
        booking.setParcelServiceCost(cost);
        booking.setCustomer(customer);
        booking.setBookedBy(ParcelBooking.BookingSource.OFFICER);
        booking.setBookedByUser(officer);
        booking.setParcelStatus(ParcelBooking.ParcelStatus.NEW); // Default status for walk-in customer

        ParcelBooking savedBooking = parcelBookingRepository.save(booking);
        return convertToResponseDto(savedBooking);
    }

    public List<ParcelBookingResponseDto> getAllBookings() {
        return parcelBookingRepository.findAll().stream()
                .map(this::convertToResponseDto)
                .collect(Collectors.toList());
    }

    public List<ParcelBookingResponseDto> getBookingsByCustomer(Long customerId) {
        return parcelBookingRepository.findByCustomerId(customerId).stream()
                .map(this::convertToResponseDto)
                .collect(Collectors.toList());
    }

    public ParcelBookingResponseDto getBookingById(Long id) {
        ParcelBooking booking = parcelBookingRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Booking not found"));
        return convertToResponseDto(booking);
    }

    public ParcelBookingResponseDto getBookingByBookingId(String bookingId) {
        ParcelBooking booking = parcelBookingRepository.findByBookingId(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("Booking not found"));
        return convertToResponseDto(booking);
    }

    public TrackingStatusDto getTrackingStatus(String bookingId, User customer) {
        ParcelBooking booking = parcelBookingRepository.findByBookingId(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("Booking not found with ID: " + bookingId));

        // Check if the booking belongs to the authenticated customer
        if (booking.getCustomer() == null || !booking.getCustomer().getId().equals(customer.getId())) {
            throw new IllegalArgumentException("You can only track your own bookings");
        }

        return convertToTrackingStatusDto(booking);
    }

    public TrackingStatusDto getTrackingStatusByCustomerId(String bookingId, String customerId) {
        ParcelBooking booking = parcelBookingRepository.findByBookingId(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("Booking not found with ID: " + bookingId));

        // Check if the booking belongs to the customer with the provided customerId
        if (booking.getCustomer() == null || !booking.getCustomer().getCustomerId().equals(customerId)) {
            throw new IllegalArgumentException("Booking does not belong to the specified customer");
        }

        return convertToTrackingStatusDto(booking);
    }

    public OfficerTrackingStatusDto getOfficerTrackingStatus(String bookingId) {
        ParcelBooking booking = parcelBookingRepository.findByBookingId(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("Booking not found with ID: " + bookingId));

        return convertToOfficerTrackingStatusDto(booking);
    }

    public PickupDropUpdateDto getPickupDropUpdateInfo(String bookingId) {
        ParcelBooking booking = parcelBookingRepository.findByBookingId(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("Booking not found with ID: " + bookingId));

        return convertToPickupDropUpdateDto(booking);
    }

    public PickupDropUpdateDto updatePickupDropTimes(String bookingId, LocalDateTime newPickupTime,
            LocalDateTime newDropoffTime) {
        ParcelBooking booking = parcelBookingRepository.findByBookingId(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("Booking not found with ID: " + bookingId));

        // Validate that new times are in the future
        LocalDateTime now = LocalDateTime.now();
        if (newPickupTime.isBefore(now)) {
            throw new IllegalArgumentException("New pickup time cannot be in the past");
        }
        if (newDropoffTime.isBefore(now)) {
            throw new IllegalArgumentException("New drop-off time cannot be in the past");
        }
        if (newDropoffTime.isBefore(newPickupTime)) {
            throw new IllegalArgumentException("Drop-off time cannot be before pickup time");
        }

        // Update the times
        booking.setParcelPickupTime(newPickupTime);
        booking.setParcelDropoffTime(newDropoffTime);

        // Save the updated booking
        ParcelBooking savedBooking = parcelBookingRepository.save(booking);

        return convertToPickupDropUpdateDto(savedBooking);
    }

    public OfficerDeliveryStatusDto getOfficerDeliveryStatusInfo(String bookingId) {
        ParcelBooking booking = parcelBookingRepository.findByBookingId(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("Booking not found with ID: " + bookingId));

        return convertToOfficerDeliveryStatusDto(booking);
    }

    public OfficerDeliveryStatusDto updateParcelDeliveryStatus(String bookingId, String newStatus) {
        ParcelBooking booking = parcelBookingRepository.findByBookingId(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("Booking not found with ID: " + bookingId));

        // Validate the new status
        ParcelBooking.ParcelStatus status;
        try {
            status = ParcelBooking.ParcelStatus.valueOf(newStatus.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid parcel status: " + newStatus +
                    ". Valid statuses are: NEW, SCHEDULED, BOOKED, ASSIGNED, PICKED_UP, IN_TRANSIT, OUT_FOR_DELIVERY, DELIVERED, CANCELLED");
        }

        // Update the status
        booking.setParcelStatus(status);
        ParcelBooking savedBooking = parcelBookingRepository.save(booking);

        return convertToOfficerDeliveryStatusDto(savedBooking);
    }

    public CancellationResponseDto cancelBookingAsCustomer(String bookingId, User customer) {
        ParcelBooking booking = parcelBookingRepository.findByBookingId(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("Booking cancel failed, incorrect Booking ID"));

        // Check if the booking belongs to the authenticated customer
        if (booking.getCustomer() == null || !booking.getCustomer().getId().equals(customer.getId())) {
            throw new IllegalArgumentException("You can only cancel your own bookings");
        }

        // Check if booking can be cancelled (only 'booked' status can be cancelled by
        // customers)
        if (booking.getParcelStatus() != ParcelBooking.ParcelStatus.BOOKED &&
                booking.getParcelStatus() != ParcelBooking.ParcelStatus.NEW &&
                booking.getParcelStatus() != ParcelBooking.ParcelStatus.SCHEDULED) {
            throw new IllegalArgumentException(
                    "Booking cannot be cancelled. Only bookings with status 'BOOKED', 'NEW', or 'SCHEDULED' can be cancelled");
        }

        // Soft cancel - change status to CANCELLED
        booking.setParcelStatus(ParcelBooking.ParcelStatus.CANCELLED);
        ParcelBooking cancelledBooking = parcelBookingRepository.save(booking);

        return createCancellationResponse(cancelledBooking, "Customer",
                "Booking cancelled successfully! Booking Amount will be refunded to the customer account within 5 working days");
    }

    public CancellationResponseDto cancelBookingAsOfficer(String bookingId, User officer) {
        ParcelBooking booking = parcelBookingRepository.findByBookingId(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("Booking cancel failed"));

        // Officers cannot cancel bookings that are delivered or in transit
        if (booking.getParcelStatus() == ParcelBooking.ParcelStatus.DELIVERED ||
                booking.getParcelStatus() == ParcelBooking.ParcelStatus.IN_TRANSIT) {
            throw new IllegalArgumentException(
                    "Admin won't be able to cancel the bookings of the parcels, whose booking status is either 'delivered' or 'in transit'");
        }

        // Soft cancel - change status to CANCELLED
        booking.setParcelStatus(ParcelBooking.ParcelStatus.CANCELLED);
        ParcelBooking cancelledBooking = parcelBookingRepository.save(booking);

        return createCancellationResponse(cancelledBooking, "Officer",
                "Booking cancelled successfully and Booking Amount will be refunded to the customer account within 5 working days");
    }

    private CancellationResponseDto createCancellationResponse(ParcelBooking booking, String cancelledBy,
            String message) {
        CancellationResponseDto response = new CancellationResponseDto();
        response.setBookingId(booking.getBookingId());
        response.setCustomerName(booking.getCustomer() != null ? booking.getCustomer().getCustomerName() : "Unknown");
        response.setMessage(message);
        response.setStatus("CANCELLED");
        response.setRefundAmount(booking.getParcelServiceCost());
        response.setCancellationTime(LocalDateTime.now());
        response.setCancellationReason("Cancelled by " + cancelledBy);
        return response;
    }

    private ParcelBookingResponseDto convertToResponseDto(ParcelBooking booking) {
        ParcelBookingResponseDto dto = new ParcelBookingResponseDto();
        dto.setId(booking.getId());
        dto.setBookingId(booking.getBookingId());
        dto.setReceiverName(booking.getReceiverName());
        dto.setReceiverAddress(booking.getReceiverAddress());
        dto.setReceiverPin(booking.getReceiverPin());
        dto.setReceiverMobile(booking.getReceiverMobile());
        dto.setParcelWeightInGram(booking.getParcelWeightInGram());
        dto.setParcelContentsDescription(booking.getParcelContentsDescription());
        dto.setParcelDeliveryType(booking.getParcelDeliveryType());
        dto.setParcelPackingPreference(booking.getParcelPackingPreference());
        dto.setParcelPickupTime(booking.getParcelPickupTime());
        dto.setParcelDropoffTime(booking.getParcelDropoffTime());
        dto.setParcelServiceCost(booking.getParcelServiceCost());
        dto.setBookedBy(booking.getBookedBy());
        dto.setParcelStatus(booking.getParcelStatus() != null ? booking.getParcelStatus().name() : "UNKNOWN");

        // Always include customer info if customer exists
        if (booking.getCustomer() != null) {
            ParcelBookingResponseDto.CustomerInfoDto customerDto = new ParcelBookingResponseDto.CustomerInfoDto();
            customerDto.setId(booking.getCustomer().getId());
            customerDto.setCustomerId(booking.getCustomer().getCustomerId());
            customerDto.setCustomerName(booking.getCustomer().getCustomerName());
            customerDto.setEmail(booking.getCustomer().getEmail());
            customerDto.setMobileNumber(booking.getCustomer().getMobileNumber());
            customerDto.setAddress(booking.getCustomer().getAddress());
            dto.setCustomer(customerDto);
        }

        return dto;
    }

    private TrackingStatusDto convertToTrackingStatusDto(ParcelBooking booking) {
        TrackingStatusDto dto = new TrackingStatusDto();
        dto.setBookingId(booking.getBookingId());
        dto.setReceiverName(booking.getReceiverName());
        dto.setReceiverAddress(booking.getReceiverAddress());
        dto.setDateOfBooking(booking.getParcelPickupTime()); // Using pickup time as booking date
        dto.setParcelStatus(booking.getParcelStatus() != null ? booking.getParcelStatus().name() : "PENDING");

        if (booking.getCustomer() != null) {
            dto.setCustomerName(booking.getCustomer().getCustomerName());
            dto.setCustomerEmail(booking.getCustomer().getEmail());
            dto.setCustomerMobile(booking.getCustomer().getMobileNumber());
            dto.setCustomerAddress(booking.getCustomer().getAddress());
        }

        return dto;
    }

    private OfficerTrackingStatusDto convertToOfficerTrackingStatusDto(ParcelBooking booking) {
        OfficerTrackingStatusDto dto = new OfficerTrackingStatusDto();
        dto.setBookingId(booking.getBookingId());
        dto.setReceiverName(booking.getReceiverName());
        dto.setReceiverAddress(booking.getReceiverAddress());
        dto.setDateOfBooking(booking.getParcelPickupTime()); // Using pickup time as booking date
        dto.setParcelStatus(booking.getParcelStatus() != null ? booking.getParcelStatus().name() : "PENDING");

        if (booking.getCustomer() != null) {
            dto.setFullName(booking.getCustomer().getCustomerName());
            dto.setAddress(booking.getCustomer().getAddress());
            dto.setCustomerEmail(booking.getCustomer().getEmail());
            dto.setCustomerMobile(booking.getCustomer().getMobileNumber());
            dto.setCustomerId(booking.getCustomer().getCustomerId());
        }

        return dto;
    }

    private PickupDropUpdateDto convertToPickupDropUpdateDto(ParcelBooking booking) {
        PickupDropUpdateDto dto = new PickupDropUpdateDto();
        dto.setBookingId(booking.getBookingId());
        dto.setReceiverName(booking.getReceiverName());
        dto.setReceiverAddress(booking.getReceiverAddress());
        dto.setDateOfBooking(booking.getParcelPickupTime()); // Using pickup time as booking date
        dto.setParcelStatus(booking.getParcelStatus() != null ? booking.getParcelStatus().name() : "PENDING");
        dto.setCurrentPickupTime(booking.getParcelPickupTime());
        dto.setCurrentDropoffTime(booking.getParcelDropoffTime());

        if (booking.getCustomer() != null) {
            dto.setFullName(booking.getCustomer().getCustomerName());
            dto.setAddress(booking.getCustomer().getAddress());
        }

        return dto;
    }

    private OfficerDeliveryStatusDto convertToOfficerDeliveryStatusDto(ParcelBooking booking) {
        OfficerDeliveryStatusDto dto = new OfficerDeliveryStatusDto();
        dto.setBookingId(booking.getBookingId());
        dto.setReceiverName(booking.getReceiverName());
        dto.setReceiverAddress(booking.getReceiverAddress());
        dto.setDateOfBooking(booking.getParcelPickupTime()); // Using pickup time as booking date
        dto.setCurrentParcelStatus(booking.getParcelStatus() != null ? booking.getParcelStatus().name() : "PENDING");

        if (booking.getCustomer() != null) {
            dto.setFullName(booking.getCustomer().getCustomerName());
            dto.setAddress(booking.getCustomer().getAddress());
        }

        return dto;
    }

    private String generateUniqueBookingId() {
        Random random = new Random();
        String bookingId;
        do {
            // Generate a random number between 10000 and 99999
            bookingId = "BOOK" + String.format("%05d", random.nextInt(90000) + 10000);
        } while (parcelBookingRepository.existsByBookingId(bookingId));

        return bookingId;
    }
}
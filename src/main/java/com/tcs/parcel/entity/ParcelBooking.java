package com.tcs.parcel.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "parcel_bookings")
public class ParcelBooking {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(unique = true)
	private String bookingId;

	private String receiverName;
	private String receiverAddress;
	private String receiverPin;
	private String receiverMobile;
	private int parcelWeightInGram;
	private String parcelContentsDescription;
	private String parcelDeliveryType;
	private String parcelPackingPreference;
	private LocalDateTime parcelPickupTime;
	private LocalDateTime parcelDropoffTime;
	private double parcelServiceCost;

	@Enumerated(EnumType.STRING)
	private BookingSource bookedBy;

	@Enumerated(EnumType.STRING)
	private ParcelStatus parcelStatus;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "booked_by_user_id")
	private User bookedByUser;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "customer_id")
	private User customer;

	public enum BookingSource {
		CUSTOMER, OFFICER
	}

	public enum ParcelStatus {
		NEW, SCHEDULED, BOOKED, ASSIGNED, PICKED_UP, IN_TRANSIT, OUT_FOR_DELIVERY, DELIVERED, CANCELLED
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getBookingId() {
		return bookingId;
	}

	public void setBookingId(String bookingId) {
		this.bookingId = bookingId;
	}

	public String getReceiverName() {
		return receiverName;
	}

	public void setReceiverName(String receiverName) {
		this.receiverName = receiverName;
	}

	public String getReceiverAddress() {
		return receiverAddress;
	}

	public void setReceiverAddress(String receiverAddress) {
		this.receiverAddress = receiverAddress;
	}

	public String getReceiverPin() {
		return receiverPin;
	}

	public void setReceiverPin(String receiverPin) {
		this.receiverPin = receiverPin;
	}

	public String getReceiverMobile() {
		return receiverMobile;
	}

	public void setReceiverMobile(String receiverMobile) {
		this.receiverMobile = receiverMobile;
	}

	public int getParcelWeightInGram() {
		return parcelWeightInGram;
	}

	public void setParcelWeightInGram(int parcelWeightInGram) {
		this.parcelWeightInGram = parcelWeightInGram;
	}

	public String getParcelContentsDescription() {
		return parcelContentsDescription;
	}

	public void setParcelContentsDescription(String parcelContentsDescription) {
		this.parcelContentsDescription = parcelContentsDescription;
	}

	public String getParcelDeliveryType() {
		return parcelDeliveryType;
	}

	public void setParcelDeliveryType(String parcelDeliveryType) {
		this.parcelDeliveryType = parcelDeliveryType;
	}

	public String getParcelPackingPreference() {
		return parcelPackingPreference;
	}

	public void setParcelPackingPreference(String parcelPackingPreference) {
		this.parcelPackingPreference = parcelPackingPreference;
	}

	public LocalDateTime getParcelPickupTime() {
		return parcelPickupTime;
	}

	public void setParcelPickupTime(LocalDateTime parcelPickupTime) {
		this.parcelPickupTime = parcelPickupTime;
	}

	public LocalDateTime getParcelDropoffTime() {
		return parcelDropoffTime;
	}

	public void setParcelDropoffTime(LocalDateTime parcelDropoffTime) {
		this.parcelDropoffTime = parcelDropoffTime;
	}

	public double getParcelServiceCost() {
		return parcelServiceCost;
	}

	public void setParcelServiceCost(double parcelServiceCost) {
		this.parcelServiceCost = parcelServiceCost;
	}

	public BookingSource getBookedBy() {
		return bookedBy;
	}

	public void setBookedBy(BookingSource bookedBy) {
		this.bookedBy = bookedBy;
	}

	public ParcelStatus getParcelStatus() {
		return parcelStatus;
	}

	public void setParcelStatus(ParcelStatus parcelStatus) {
		this.parcelStatus = parcelStatus;
	}

	public User getBookedByUser() {
		return bookedByUser;
	}

	public void setBookedByUser(User bookedByUser) {
		this.bookedByUser = bookedByUser;
	}

	public User getCustomer() {
		return customer;
	}

	public void setCustomer(User customer) {
		this.customer = customer;
	}
}
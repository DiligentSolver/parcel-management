package com.tcs.parcel.dto;

import com.tcs.parcel.entity.ParcelBooking;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ParcelBookingResponseDto {
	private Long id;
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
	private ParcelBooking.BookingSource bookedBy;
	private String parcelStatus;
	private CustomerInfoDto customer;

	@Data
	public static class CustomerInfoDto {
		private Long id;
		private String customerId;
		private String customerName;
		private String email;
		private String mobileNumber;
		private String address;

		public Long getId() {
			return id;
		}

		public void setId(Long id) {
			this.id = id;
		}

		public String getCustomerId() {
			return customerId;
		}

		public void setCustomerId(String customerId) {
			this.customerId = customerId;
		}

		public String getCustomerName() {
			return customerName;
		}

		public void setCustomerName(String customerName) {
			this.customerName = customerName;
		}

		public String getEmail() {
			return email;
		}

		public void setEmail(String email) {
			this.email = email;
		}

		public String getMobileNumber() {
			return mobileNumber;
		}

		public void setMobileNumber(String mobileNumber) {
			this.mobileNumber = mobileNumber;
		}

		public String getAddress() {
			return address;
		}

		public void setAddress(String address) {
			this.address = address;
		}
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

	public ParcelBooking.BookingSource getBookedBy() {
		return bookedBy;
	}

	public void setBookedBy(ParcelBooking.BookingSource bookedBy) {
		this.bookedBy = bookedBy;
	}

	public String getParcelStatus() {
		return parcelStatus;
	}

	public void setParcelStatus(String parcelStatus) {
		this.parcelStatus = parcelStatus;
	}

	public CustomerInfoDto getCustomer() {
		return customer;
	}

	public void setCustomer(CustomerInfoDto customer) {
		this.customer = customer;
	}
}
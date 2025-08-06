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

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private User customer;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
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

	public User getCustomer() {
		return customer;
	}

	public void setCustomer(User customer) {
		this.customer = customer;
	}
}
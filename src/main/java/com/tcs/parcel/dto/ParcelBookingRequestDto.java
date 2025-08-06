package com.tcs.parcel.dto;

import jakarta.validation.constraints.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ParcelBookingRequestDto {
    @NotBlank
    private String receiverName;
    @NotBlank
    private String receiverAddress;
    @NotBlank
    private String receiverPin;
    @NotBlank
    private String receiverMobile;
    @Min(1)
    private int parcelWeightInGram;
    @NotBlank
    private String parcelContentsDescription;
    @NotBlank
    private String parcelDeliveryType;
    @NotBlank
    private String parcelPackingPreference;
    @NotNull
    private LocalDateTime parcelPickupTime;
    @NotNull
    private LocalDateTime parcelDropoffTime;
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
}
package com.tcs.parcel.service;

import com.tcs.parcel.dto.ParcelBookingRequestDto;
import com.tcs.parcel.entity.ParcelBooking;
import com.tcs.parcel.entity.User;
import com.tcs.parcel.repository.ParcelBookingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ParcelBookingService {
    private static final double BASE_RATE = 50.0;
    private static final double WEIGHT_RATE = 0.02; // per gram
    private static final double TAX_RATE = 0.18; // 18%

    @Autowired
    private ParcelBookingRepository parcelBookingRepository;

    public double calculateCost(int weightInGram, String deliveryType, String packingPreference) {
        double deliveryCharge = "EXPRESS".equalsIgnoreCase(deliveryType) ? 30.0 : 10.0;
        double packingCharge = "SPECIAL".equalsIgnoreCase(packingPreference) ? 20.0 : 0.0;
        double weightCharge = weightInGram * WEIGHT_RATE;
        double subtotal = BASE_RATE + weightCharge + deliveryCharge + packingCharge;
        return subtotal * (1 + TAX_RATE);
    }

    public ParcelBooking createBooking(ParcelBookingRequestDto dto, User customer) {
        ParcelBooking booking = new ParcelBooking();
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
        return parcelBookingRepository.save(booking);
    }
}
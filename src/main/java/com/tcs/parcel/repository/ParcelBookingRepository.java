package com.tcs.parcel.repository;

import com.tcs.parcel.entity.ParcelBooking;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ParcelBookingRepository extends JpaRepository<ParcelBooking, Long> {
}
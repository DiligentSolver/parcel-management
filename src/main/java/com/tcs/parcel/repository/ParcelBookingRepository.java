package com.tcs.parcel.repository;

import com.tcs.parcel.entity.ParcelBooking;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ParcelBookingRepository extends JpaRepository<ParcelBooking, Long> {
    Optional<ParcelBooking> findByBookingId(String bookingId);

    boolean existsByBookingId(String bookingId);

    List<ParcelBooking> findByCustomerId(Long customerId);
}
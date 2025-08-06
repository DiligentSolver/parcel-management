package com.tcs.parcel.repository;

import com.tcs.parcel.entity.Feedback;
import com.tcs.parcel.entity.ParcelBooking;
import com.tcs.parcel.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface FeedbackRepository extends JpaRepository<Feedback, Long> {
    Optional<Feedback> findByBookingAndCustomer(ParcelBooking booking, User customer);

    List<Feedback> findByCustomer(User customer);

    @Query("SELECT f FROM Feedback f JOIN f.booking b WHERE b.parcelStatus = 'DELIVERED' ORDER BY f.feedbackDate DESC")
    List<Feedback> findAllDeliveredParcelFeedback();

    boolean existsByBookingAndCustomer(ParcelBooking booking, User customer);
}
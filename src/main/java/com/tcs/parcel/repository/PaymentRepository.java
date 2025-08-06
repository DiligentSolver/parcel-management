package com.tcs.parcel.repository;

import com.tcs.parcel.entity.Payment;
import com.tcs.parcel.entity.ParcelBooking;
import com.tcs.parcel.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
    Optional<Payment> findByBooking(ParcelBooking booking);

    Optional<Payment> findByPaymentId(String paymentId);

    Optional<Payment> findByTransactionId(String transactionId);

    List<Payment> findByCustomer(User customer);

    boolean existsByPaymentId(String paymentId);

    boolean existsByTransactionId(String transactionId);
}
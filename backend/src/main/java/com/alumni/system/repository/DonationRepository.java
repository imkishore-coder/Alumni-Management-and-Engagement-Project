package com.alumni.system.repository;

import com.alumni.system.entity.Donation;
import com.alumni.system.enums.PaymentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;

public interface DonationRepository extends JpaRepository<Donation, Long> {

    @Query("SELECT COALESCE(SUM(d.amount), 0) FROM Donation d WHERE d.paymentStatus = :status")
    BigDecimal sumAmountByStatus(PaymentStatus status);

    boolean existsByTransactionRef(String transactionRef);

    Page<Donation> findByDonor_UserId(Long donorUserId, Pageable pageable);

    Page<Donation> findAllByOrderByDonatedAtDesc(Pageable pageable);
}


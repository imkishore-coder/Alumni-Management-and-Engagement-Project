package com.alumni.system.service.impl;

import com.alumni.system.dto.request.DonationCreateRequest;
import com.alumni.system.dto.response.DonationResponse;
import com.alumni.system.dto.response.PagedResponse;
import com.alumni.system.entity.Donation;
import com.alumni.system.entity.User;
import com.alumni.system.enums.PaymentStatus;
import com.alumni.system.exception.DuplicateResourceException;
import com.alumni.system.exception.ResourceNotFoundException;
import com.alumni.system.repository.DonationRepository;
import com.alumni.system.repository.UserRepository;
import com.alumni.system.service.DonationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * NOTE on payment_status: this system does not integrate a real payment
 * gateway (Stripe/Razorpay/etc.) — that's outside the stated spec, which
 * only asks for "Donate to College" record-keeping and "View Donation
 * History". We treat {@code transactionRef} as a receipt/reference the
 * donor already obtained from completing payment externally, and record
 * the donation as SUCCESS immediately.
 * <p>
 * If a real gateway is integrated later, the correct change is: create the
 * row as PENDING here, then have a gateway webhook controller transition it
 * to SUCCESS/FAILED — do not flip this default without adding that webhook
 * path, or donations will be silently marked successful without payment
 * ever having been verified server-side.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class DonationServiceImpl implements DonationService {

    private final DonationRepository donationRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public DonationResponse recordDonation(Long donorUserId, DonationCreateRequest request) {

        User donor = userRepository.findById(donorUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", donorUserId));

        if (donationRepository.existsByTransactionRef(request.getTransactionRef())) {
            throw new DuplicateResourceException(
                    "A donation with this transaction reference has already been recorded.");
        }

        Donation donation = Donation.builder()
                .donor(donor)
                .amount(request.getAmount())
                .currency(StringUtils.hasText(request.getCurrency()) ? request.getCurrency() : "INR")
                .purpose(request.getPurpose())
                .paymentMethod(request.getPaymentMethod())
                .transactionRef(request.getTransactionRef())
                .paymentStatus(PaymentStatus.SUCCESS)
                .isAnonymous(request.isAnonymous())
                .build();

        Donation saved = donationRepository.save(donation);
        log.info("Donation recorded: {} {} from user {} (ref: {})",
                saved.getCurrency(), saved.getAmount(), donorUserId, saved.getTransactionRef());

        return toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public DonationResponse getDonationById(Long donationId) {
        Donation donation = donationRepository.findById(donationId)
                .orElseThrow(() -> new ResourceNotFoundException("Donation", "id", donationId));
        return toResponse(donation);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<DonationResponse> getMyDonationHistory(Long donorUserId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("donatedAt").descending());
        var donationPage = donationRepository.findByDonor_UserId(donorUserId, pageable);
        return PagedResponse.from(donationPage.map(this::toResponse));
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<DonationResponse> getAllDonations(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("donatedAt").descending());
        var donationPage = donationRepository.findAllByOrderByDonatedAtDesc(pageable);
        return PagedResponse.from(donationPage.map(this::toResponse));
    }

    // ------------------------------------------------------------------

    private DonationResponse toResponse(Donation donation) {
        boolean anonymous = Boolean.TRUE.equals(donation.getIsAnonymous());
        User donor = donation.getDonor();

        return DonationResponse.builder()
                .donationId(donation.getDonationId())
                .donorUserId(anonymous ? null : donor.getUserId())
                .donorName(anonymous ? null : donor.getFirstName() + " " + donor.getLastName())
                .amount(donation.getAmount())
                .currency(donation.getCurrency())
                .purpose(donation.getPurpose())
                .paymentMethod(donation.getPaymentMethod())
                .transactionRef(donation.getTransactionRef())
                .paymentStatus(donation.getPaymentStatus().name())
                .isAnonymous(anonymous)
                .donatedAt(donation.getDonatedAt())
                .build();
    }
}

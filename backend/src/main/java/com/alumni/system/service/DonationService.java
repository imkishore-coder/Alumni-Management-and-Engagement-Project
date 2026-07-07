package com.alumni.system.service;

import com.alumni.system.dto.request.DonationCreateRequest;
import com.alumni.system.dto.response.DonationResponse;
import com.alumni.system.dto.response.PagedResponse;

public interface DonationService {

    /**
     * Records a donation. NOTE: this system has no integrated payment
     * gateway — the spec scope is "Donate to College" record-keeping, not
     * payment processing. The caller is expected to have already completed
     * payment through an external processor and is submitting the resulting
     * receipt/reference here. Status is recorded as SUCCESS on creation;
     * see the class-level note in {@code DonationServiceImpl} for the
     * reasoning and how to adapt this if a real gateway is integrated later.
     */
    DonationResponse recordDonation(Long donorUserId, DonationCreateRequest request);

    DonationResponse getDonationById(Long donationId);

    PagedResponse<DonationResponse> getMyDonationHistory(Long donorUserId, int page, int size);

    PagedResponse<DonationResponse> getAllDonations(int page, int size);
}

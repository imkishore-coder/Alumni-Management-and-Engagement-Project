package com.alumni.system.controller;

import com.alumni.system.dto.request.DonationCreateRequest;
import com.alumni.system.dto.response.ApiResponse;
import com.alumni.system.dto.response.DonationResponse;
import com.alumni.system.dto.response.PagedResponse;
import com.alumni.system.security.UserPrincipal;
import com.alumni.system.service.DonationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/**
 * Donations are framed around Alumni in the spec ("Donate to College" /
 * "View Donation History" under Alumni Features), but the schema and
 * service allow any authenticated user as donor — students or admins may
 * reasonably want to contribute too, and restricting it would add
 * complexity without a clear requirement to do so.
 */
@RestController
@RequestMapping("/donations")
@RequiredArgsConstructor
public class DonationController {

    private final DonationService donationService;

    @PostMapping
    public ResponseEntity<ApiResponse<DonationResponse>> recordDonation(
            @Valid @RequestBody DonationCreateRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        DonationResponse response = donationService.recordDonation(principal.getUserId(), request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Thank you! Your donation has been recorded.", response));
    }

    @GetMapping("/{donationId}")
    public ResponseEntity<ApiResponse<DonationResponse>> getDonation(@PathVariable Long donationId) {
        DonationResponse response = donationService.getDonationById(donationId);
        return ResponseEntity.ok(ApiResponse.success("Donation retrieved", response));
    }

    @GetMapping("/my-history")
    public ResponseEntity<ApiResponse<PagedResponse<DonationResponse>>> getMyDonationHistory(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        PagedResponse<DonationResponse> response =
                donationService.getMyDonationHistory(principal.getUserId(), page, size);
        return ResponseEntity.ok(ApiResponse.success("Your donation history retrieved", response));
    }
}

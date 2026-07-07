package com.alumni.system.controller;

import com.alumni.system.dto.response.ApiResponse;
import com.alumni.system.dto.response.DonationResponse;
import com.alumni.system.dto.response.PagedResponse;
import com.alumni.system.service.DonationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin/donations")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminDonationController {

    private final DonationService donationService;

    @GetMapping
    public ResponseEntity<ApiResponse<PagedResponse<DonationResponse>>> getAllDonations(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        PagedResponse<DonationResponse> response = donationService.getAllDonations(page, size);
        return ResponseEntity.ok(ApiResponse.success("All donations retrieved", response));
    }
}

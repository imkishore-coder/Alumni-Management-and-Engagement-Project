package com.alumni.system.controller;

import com.alumni.system.dto.request.ConnectionRequestCreate;
import com.alumni.system.dto.response.ApiResponse;
import com.alumni.system.dto.response.ConnectionResponse;
import com.alumni.system.dto.response.PagedResponse;
import com.alumni.system.security.UserPrincipal;
import com.alumni.system.service.ConnectionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/connections")
@RequiredArgsConstructor
public class ConnectionController {

    private final ConnectionService connectionService;

    @PostMapping
    public ResponseEntity<ApiResponse<ConnectionResponse>> sendRequest(
            @Valid @RequestBody ConnectionRequestCreate request,
            @AuthenticationPrincipal UserPrincipal principal) {
        ConnectionResponse response = connectionService.sendRequest(principal.getUserId(), request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Connection request sent", response));
    }

    @PatchMapping("/{connectionId}/respond")
    public ResponseEntity<ApiResponse<ConnectionResponse>> respondToRequest(
            @PathVariable Long connectionId,
            @RequestParam boolean accept,
            @AuthenticationPrincipal UserPrincipal principal) {
        ConnectionResponse response = connectionService.respondToRequest(connectionId, principal.getUserId(), accept);
        String message = accept ? "Connection request accepted" : "Connection request declined";
        return ResponseEntity.ok(ApiResponse.success(message, response));
    }

    @GetMapping("/pending")
    public ResponseEntity<ApiResponse<PagedResponse<ConnectionResponse>>> getPendingRequests(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        PagedResponse<ConnectionResponse> response =
                connectionService.getPendingRequestsForUser(principal.getUserId(), page, size);
        return ResponseEntity.ok(ApiResponse.success("Pending requests retrieved", response));
    }

    @GetMapping("/my-connections")
    public ResponseEntity<ApiResponse<PagedResponse<ConnectionResponse>>> getMyConnections(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        PagedResponse<ConnectionResponse> response =
                connectionService.getMyConnections(principal.getUserId(), page, size);
        return ResponseEntity.ok(ApiResponse.success("Your connections retrieved", response));
    }
}

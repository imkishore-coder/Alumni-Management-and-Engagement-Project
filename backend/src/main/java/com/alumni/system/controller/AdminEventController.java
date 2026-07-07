package com.alumni.system.controller;

import com.alumni.system.dto.request.EventCreateRequest;
import com.alumni.system.dto.request.EventUpdateRequest;
import com.alumni.system.dto.response.*;
import com.alumni.system.security.UserPrincipal;
import com.alumni.system.service.EventService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin/events")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminEventController {

    private final EventService eventService;

    @PostMapping
    public ResponseEntity<ApiResponse<EventResponse>> createEvent(
            @Valid @RequestBody EventCreateRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        EventResponse response = eventService.createEvent(request, principal.getUserId());
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Event created successfully", response));
    }

    @PutMapping("/{eventId}")
    public ResponseEntity<ApiResponse<EventResponse>> updateEvent(
            @PathVariable Long eventId, @Valid @RequestBody EventUpdateRequest request) {
        EventResponse response = eventService.updateEvent(eventId, request);
        return ResponseEntity.ok(ApiResponse.success("Event updated successfully", response));
    }

    @DeleteMapping("/{eventId}")
    public ResponseEntity<ApiResponse<Void>> deleteEvent(@PathVariable Long eventId) {
        eventService.deleteEvent(eventId);
        return ResponseEntity.ok(ApiResponse.success("Event deleted successfully"));
    }

    @GetMapping("/{eventId}/attendees")
    public ResponseEntity<ApiResponse<PagedResponse<EventRegistrationResponse>>> getAttendees(
            @PathVariable Long eventId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        PagedResponse<EventRegistrationResponse> response = eventService.getEventAttendees(eventId, page, size);
        return ResponseEntity.ok(ApiResponse.success("Attendees retrieved", response));
    }

    @PatchMapping("/{eventId}/attendees/{userId}/attendance")
    public ResponseEntity<ApiResponse<EventRegistrationResponse>> markAttendance(
            @PathVariable Long eventId, @PathVariable Long userId,
            @RequestParam String status) {
        EventRegistrationResponse response = eventService.markAttendance(eventId, userId, status);
        return ResponseEntity.ok(ApiResponse.success("Attendance updated", response));
    }
}

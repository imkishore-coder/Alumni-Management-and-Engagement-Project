package com.alumni.system.controller;

import com.alumni.system.dto.response.*;
import com.alumni.system.security.UserPrincipal;
import com.alumni.system.service.EventService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/**
 * Event browsing and self-service registration, available to any
 * authenticated user (Student, Alumni, or Admin) — finer-grained than the
 * admin-only CRUD endpoints in {@link AdminEventController}.
 */
@RestController
@RequestMapping("/events")
@RequiredArgsConstructor
public class EventController {

    private final EventService eventService;

    @GetMapping("/{eventId}")
    public ResponseEntity<ApiResponse<EventResponse>> getEvent(
            @PathVariable Long eventId, @AuthenticationPrincipal UserPrincipal principal) {
        EventResponse response = eventService.getEventById(eventId, principal.getUserId());
        return ResponseEntity.ok(ApiResponse.success("Event retrieved", response));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PagedResponse<EventResponse>>> searchEvents(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String eventType,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @AuthenticationPrincipal UserPrincipal principal) {
        PagedResponse<EventResponse> response =
                eventService.searchEvents(keyword, status, eventType, principal.getUserId(), page, size);
        return ResponseEntity.ok(ApiResponse.success("Events retrieved", response));
    }

    @GetMapping("/upcoming")
    public ResponseEntity<ApiResponse<PagedResponse<EventResponse>>> getUpcomingEvents(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @AuthenticationPrincipal UserPrincipal principal) {
        PagedResponse<EventResponse> response = eventService.getUpcomingEvents(principal.getUserId(), page, size);
        return ResponseEntity.ok(ApiResponse.success("Upcoming events retrieved", response));
    }

    @PostMapping("/{eventId}/register")
    public ResponseEntity<ApiResponse<EventRegistrationResponse>> registerForEvent(
            @PathVariable Long eventId, @AuthenticationPrincipal UserPrincipal principal) {
        EventRegistrationResponse response = eventService.registerForEvent(eventId, principal.getUserId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Successfully registered for the event", response));
    }

    @DeleteMapping("/{eventId}/register")
    public ResponseEntity<ApiResponse<Void>> cancelRegistration(
            @PathVariable Long eventId, @AuthenticationPrincipal UserPrincipal principal) {
        eventService.cancelRegistration(eventId, principal.getUserId());
        return ResponseEntity.ok(ApiResponse.success("Registration cancelled successfully"));
    }

    @GetMapping("/my-registrations")
    public ResponseEntity<ApiResponse<PagedResponse<EventResponse>>> getMyRegisteredEvents(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        PagedResponse<EventResponse> response = eventService.getMyRegisteredEvents(principal.getUserId(), page, size);
        return ResponseEntity.ok(ApiResponse.success("Your registered events retrieved", response));
    }
}

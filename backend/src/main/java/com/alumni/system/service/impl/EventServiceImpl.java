package com.alumni.system.service.impl;

import com.alumni.system.dto.request.EventCreateRequest;
import com.alumni.system.dto.request.EventUpdateRequest;
import com.alumni.system.dto.response.EventRegistrationResponse;
import com.alumni.system.dto.response.EventResponse;
import com.alumni.system.dto.response.PagedResponse;
import com.alumni.system.entity.Event;
import com.alumni.system.entity.EventRegistration;
import com.alumni.system.entity.User;
import com.alumni.system.enums.AttendanceStatus;
import com.alumni.system.enums.EventStatus;
import com.alumni.system.enums.EventType;
import com.alumni.system.exception.DuplicateResourceException;
import com.alumni.system.exception.ResourceNotFoundException;
import com.alumni.system.repository.EventRegistrationRepository;
import com.alumni.system.repository.EventRepository;
import com.alumni.system.repository.UserRepository;
import com.alumni.system.service.EventService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class EventServiceImpl implements EventService {

    private final EventRepository eventRepository;
    private final EventRegistrationRepository registrationRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public EventResponse createEvent(EventCreateRequest request, Long createdByUserId) {

        User creator = userRepository.findById(createdByUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", createdByUserId));

        Event event = Event.builder()
                .title(request.getTitle().trim())
                .description(request.getDescription())
                .eventType(EventType.valueOf(request.getEventType().toUpperCase()))
                .venue(request.getVenue())
                .isOnline(request.isOnline())
                .meetingLink(request.getMeetingLink())
                .startDatetime(request.getStartDatetime())
                .endDatetime(request.getEndDatetime())
                .maxAttendees(request.getMaxAttendees())
                .bannerImageUrl(request.getBannerImageUrl())
                .status(EventStatus.UPCOMING)
                .createdBy(creator)
                .build();

        Event saved = eventRepository.save(event);
        log.info("Event created: '{}' (id={}) by user {}", saved.getTitle(), saved.getEventId(), createdByUserId);

        return toResponse(saved, null);
    }

    @Override
    @Transactional(readOnly = true)
    public EventResponse getEventById(Long eventId, Long requestingUserId) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Event", "id", eventId));

        return toResponse(event, resolveMyStatus(eventId, requestingUserId));
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<EventResponse> searchEvents(
            String keyword, String status, String eventType, Long requestingUserId, int page, int size) {

        EventStatus statusEnum = parseEnumOrNull(status, EventStatus.class);
        EventType typeEnum = parseEnumOrNull(eventType, EventType.class);

        Pageable pageable = PageRequest.of(page, size, Sort.by("startDatetime").descending());
        var eventPage = eventRepository.searchEvents(keyword, statusEnum, typeEnum, pageable);
        // Per-row lookup rather than a single bulk query: page sizes here are
        // small (typically 9-20 rows), so the extra round-trips per page are
        // a reasonable trade for reusing the same, already-correct
        // single-event lookup logic instead of duplicating it as a bulk
        // variant. Revisit with a batched IN-query lookup if page sizes grow
        // significantly or this endpoint sees high traffic.
        return PagedResponse.from(eventPage.map(e -> toResponse(e, resolveMyStatus(e.getEventId(), requestingUserId))));
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<EventResponse> getUpcomingEvents(Long requestingUserId, int page, int size) {
        // Reuses the same search path with status fixed to UPCOMING, sorted
        // soonest-first (ascending) rather than the default newest-first,
        // since "what's coming up" reads naturally in chronological order.
        Pageable pageable = PageRequest.of(page, size, Sort.by("startDatetime").ascending());
        var eventPage = eventRepository.searchEvents(null, EventStatus.UPCOMING, null, pageable);
        return PagedResponse.from(eventPage.map(e -> toResponse(e, resolveMyStatus(e.getEventId(), requestingUserId))));
    }

    @Override
    @Transactional
    public EventResponse updateEvent(Long eventId, EventUpdateRequest request) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Event", "id", eventId));

        if (request.getTitle() != null) {
            event.setTitle(request.getTitle().trim());
        }
        if (request.getDescription() != null) {
            event.setDescription(request.getDescription());
        }
        if (request.getEventType() != null) {
            event.setEventType(EventType.valueOf(request.getEventType().toUpperCase()));
        }
        if (request.getVenue() != null) {
            event.setVenue(request.getVenue());
        }
        if (request.getIsOnline() != null) {
            event.setIsOnline(request.getIsOnline());
        }
        if (request.getMeetingLink() != null) {
            event.setMeetingLink(request.getMeetingLink());
        }
        if (request.getStartDatetime() != null) {
            event.setStartDatetime(request.getStartDatetime());
        }
        if (request.getEndDatetime() != null) {
            event.setEndDatetime(request.getEndDatetime());
        }

        // Cross-field check re-validated here (not just at DTO level) because
        // a partial update could change only one of the two dates, and the
        // DTO has no way to see the merged result of old + new values.
        if (event.getEndDatetime().isBefore(event.getStartDatetime())) {
            throw new IllegalArgumentException("End date/time must not be before start date/time.");
        }

        if (request.getMaxAttendees() != null) {
            event.setMaxAttendees(request.getMaxAttendees());
        }
        if (request.getBannerImageUrl() != null) {
            event.setBannerImageUrl(request.getBannerImageUrl());
        }
        if (request.getStatus() != null) {
            event.setStatus(EventStatus.valueOf(request.getStatus().toUpperCase()));
        }

        Event saved = eventRepository.save(event);
        return toResponse(saved, null);
    }

    @Override
    @Transactional
    public void deleteEvent(Long eventId) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Event", "id", eventId));

        // Registrations reference this event via a NOT NULL FK with
        // ON DELETE CASCADE at the DB level, but — as corrected earlier in
        // this project for Student/Alumni — we delete dependent rows
        // explicitly rather than relying solely on DB-level cascade.
        var allRegistrations = registrationRepository.findByEvent_EventId(eventId);
        registrationRepository.deleteAll(allRegistrations);

        eventRepository.delete(event);
        log.info("Deleted event '{}' (id={}) and {} associated registrations",
                event.getTitle(), eventId, allRegistrations.size());
    }

    @Override
    @Transactional
    public EventRegistrationResponse registerForEvent(Long eventId, Long userId) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Event", "id", eventId));
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        if (registrationRepository.existsByEvent_EventIdAndUser_UserId(eventId, userId)) {
            throw new DuplicateResourceException("You are already registered for this event.");
        }

        if (event.getStatus() == EventStatus.CANCELLED || event.getStatus() == EventStatus.COMPLETED) {
            throw new IllegalArgumentException(
                    "Registration is closed — this event is " + event.getStatus().name().toLowerCase() + ".");
        }

        if (event.getMaxAttendees() != null) {
            long currentCount = registrationRepository.countByEvent_EventId(eventId);
            if (currentCount >= event.getMaxAttendees()) {
                throw new IllegalArgumentException("This event has reached its maximum capacity.");
            }
        }

        EventRegistration registration = EventRegistration.builder()
                .event(event)
                .user(user)
                .attendanceStatus(AttendanceStatus.REGISTERED)
                .build();

        EventRegistration saved = registrationRepository.save(registration);
        return toRegistrationResponse(saved);
    }

    @Override
    @Transactional
    public void cancelRegistration(Long eventId, Long userId) {
        EventRegistration registration = registrationRepository
                .findByEvent_EventIdAndUser_UserId(eventId, userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "You are not registered for this event."));

        registration.setAttendanceStatus(AttendanceStatus.CANCELLED);
        registrationRepository.save(registration);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<EventRegistrationResponse> getEventAttendees(Long eventId, int page, int size) {
        if (!eventRepository.existsById(eventId)) {
            throw new ResourceNotFoundException("Event", "id", eventId);
        }
        Pageable pageable = PageRequest.of(page, size, Sort.by("registrationDate").descending());
        var regPage = registrationRepository.findByEvent_EventId(eventId, pageable);
        return PagedResponse.from(regPage.map(this::toRegistrationResponse));
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<EventResponse> getMyRegisteredEvents(Long userId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("registrationDate").descending());
        var regPage = registrationRepository.findByUser_UserId(userId, pageable);
        return PagedResponse.from(regPage.map(reg -> toResponse(reg.getEvent(), reg.getAttendanceStatus().name())));
    }

    @Override
    @Transactional
    public EventRegistrationResponse markAttendance(Long eventId, Long userId, String attendanceStatus) {
        EventRegistration registration = registrationRepository
                .findByEvent_EventIdAndUser_UserId(eventId, userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No registration found for this user on this event."));

        AttendanceStatus statusEnum;
        try {
            statusEnum = AttendanceStatus.valueOf(attendanceStatus.toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException(
                    "Invalid attendance status. Must be one of: REGISTERED, ATTENDED, NO_SHOW, CANCELLED.");
        }

        registration.setAttendanceStatus(statusEnum);
        if (statusEnum == AttendanceStatus.ATTENDED) {
            registration.setCheckedInAt(java.time.LocalDateTime.now());
        }

        EventRegistration saved = registrationRepository.save(registration);
        return toRegistrationResponse(saved);
    }

    // ------------------------------------------------------------------

    private <E extends Enum<E>> E parseEnumOrNull(String value, Class<E> enumType) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return Enum.valueOf(enumType, value.toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException(
                    "Invalid value '" + value + "' for " + enumType.getSimpleName() + ".");
        }
    }

    /**
     * Looks up the requesting user's own registration status for one event,
     * or null if they're not registered (or requestingUserId is null, e.g.
     * an anonymous/system context). Shared by every read path that needs
     * per-row "am I registered" status, so the lookup logic lives in one
     * place rather than being duplicated across getEventById, searchEvents,
     * and getUpcomingEvents.
     */
    private String resolveMyStatus(Long eventId, Long requestingUserId) {
        if (requestingUserId == null) {
            return null;
        }
        return registrationRepository
                .findByEvent_EventIdAndUser_UserId(eventId, requestingUserId)
                .map(r -> r.getAttendanceStatus().name())
                .orElse(null);
    }

    private EventResponse toResponse(Event event, String myAttendanceStatus) {
        long registeredCount = registrationRepository.countByEvent_EventId(event.getEventId());
        boolean isFull = event.getMaxAttendees() != null && registeredCount >= event.getMaxAttendees();

        return EventResponse.builder()
                .eventId(event.getEventId())
                .title(event.getTitle())
                .description(event.getDescription())
                .eventType(event.getEventType() != null ? event.getEventType().name() : null)
                .venue(event.getVenue())
                .isOnline(Boolean.TRUE.equals(event.getIsOnline()))
                .meetingLink(event.getMeetingLink())
                .startDatetime(event.getStartDatetime())
                .endDatetime(event.getEndDatetime())
                .maxAttendees(event.getMaxAttendees())
                .bannerImageUrl(event.getBannerImageUrl())
                .status(event.getStatus() != null ? event.getStatus().name() : null)
                .registeredCount(registeredCount)
                .isFull(isFull)
                .createdByName(
                        event.getCreatedBy() != null
                                ? event.getCreatedBy().getFirstName() + " " + event.getCreatedBy().getLastName()
                                : null)
                .createdAt(event.getCreatedAt())
                .myAttendanceStatus(myAttendanceStatus)
                .build();
    }

    private EventRegistrationResponse toRegistrationResponse(EventRegistration registration) {
        User user = registration.getUser();
        Event event = registration.getEvent();
        return EventRegistrationResponse.builder()
                .registrationId(registration.getRegistrationId())
                .eventId(event.getEventId())
                .eventTitle(event.getTitle())
                .userId(user.getUserId())
                .userFullName(user.getFirstName() + " " + user.getLastName())
                .userEmail(user.getEmail())
                .userRole(user.getRole().getRoleName().name())
                .registrationDate(registration.getRegistrationDate())
                .attendanceStatus(registration.getAttendanceStatus().name())
                .checkedInAt(registration.getCheckedInAt())
                .build();
    }
}

package com.alumni.system.service;

import com.alumni.system.dto.request.EventCreateRequest;
import com.alumni.system.dto.request.EventUpdateRequest;
import com.alumni.system.dto.response.EventRegistrationResponse;
import com.alumni.system.dto.response.EventResponse;
import com.alumni.system.dto.response.PagedResponse;

public interface EventService {

    EventResponse createEvent(EventCreateRequest request, Long createdByUserId);

    EventResponse getEventById(Long eventId, Long requestingUserId);

    PagedResponse<EventResponse> searchEvents(String keyword, String status, String eventType, Long requestingUserId, int page, int size);

    PagedResponse<EventResponse> getUpcomingEvents(Long requestingUserId, int page, int size);

    EventResponse updateEvent(Long eventId, EventUpdateRequest request);

    void deleteEvent(Long eventId);

    EventRegistrationResponse registerForEvent(Long eventId, Long userId);

    void cancelRegistration(Long eventId, Long userId);

    PagedResponse<EventRegistrationResponse> getEventAttendees(Long eventId, int page, int size);

    PagedResponse<EventResponse> getMyRegisteredEvents(Long userId, int page, int size);

    EventRegistrationResponse markAttendance(Long eventId, Long userId, String attendanceStatus);
}

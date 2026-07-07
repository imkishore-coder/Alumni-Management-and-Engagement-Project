package com.alumni.system.repository;

import com.alumni.system.entity.EventRegistration;
import com.alumni.system.enums.AttendanceStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EventRegistrationRepository extends JpaRepository<EventRegistration, Long> {

    Optional<EventRegistration> findByEvent_EventIdAndUser_UserId(Long eventId, Long userId);

    boolean existsByEvent_EventIdAndUser_UserId(Long eventId, Long userId);

    Page<EventRegistration> findByEvent_EventId(Long eventId, Pageable pageable);

    java.util.List<EventRegistration> findByEvent_EventId(Long eventId);

    Page<EventRegistration> findByUser_UserId(Long userId, Pageable pageable);

    long countByEvent_EventId(Long eventId);

    long countByEvent_EventIdAndAttendanceStatus(Long eventId, AttendanceStatus status);
}

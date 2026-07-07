package com.alumni.system.repository;

import com.alumni.system.entity.Event;
import com.alumni.system.enums.EventStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface EventRepository extends JpaRepository<Event, Long> {

    long countByStatus(EventStatus status);

    @Query("SELECT e FROM Event e WHERE " +
           "(:keyword IS NULL OR :keyword = '' OR LOWER(e.title) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
           "AND (:status IS NULL OR e.status = :status) " +
           "AND (:eventType IS NULL OR e.eventType = :eventType)")
    Page<Event> searchEvents(
            @Param("keyword") String keyword,
            @Param("status") EventStatus status,
            @Param("eventType") com.alumni.system.enums.EventType eventType,
            Pageable pageable);

    @Query("SELECT e FROM Event e WHERE e.status = 'UPCOMING' AND e.startDatetime >= :now ORDER BY e.startDatetime ASC")
    List<Event> findUpcomingEvents(@Param("now") LocalDateTime now, Pageable pageable);

    @Query("SELECT e FROM Event e WHERE e.status = 'UPCOMING' AND e.endDatetime < :now")
    List<Event> findPastEventsStillMarkedUpcoming(@Param("now") LocalDateTime now);
}


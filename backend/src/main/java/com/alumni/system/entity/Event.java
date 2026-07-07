package com.alumni.system.entity;

import com.alumni.system.enums.EventStatus;
import com.alumni.system.enums.EventType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * Maps to the {@code events} table. Defined here (ahead of the dedicated
 * Events module) because the Admin Dashboard needs to query event counts.
 * Registration/attendance relationships are added in the Events module.
 */
@Entity
@Table(name = "events")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Event {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "event_id")
    private Long eventId;

    @Column(name = "title", nullable = false)
    private String title;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "event_type")
    private EventType eventType;

    @Column(name = "venue")
    private String venue;

    @Column(name = "is_online")
    private Boolean isOnline;

    @Column(name = "meeting_link")
    private String meetingLink;

    @Column(name = "start_datetime", nullable = false)
    private LocalDateTime startDatetime;

    @Column(name = "end_datetime", nullable = false)
    private LocalDateTime endDatetime;

    @Column(name = "max_attendees")
    private Integer maxAttendees;

    @Column(name = "banner_image_url")
    private String bannerImageUrl;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private EventStatus status;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    private User createdBy;

    @CreationTimestamp
    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", insertable = false, updatable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        if (isOnline == null) {
            isOnline = false;
        }
        if (status == null) {
            status = EventStatus.UPCOMING;
        }
    }
}

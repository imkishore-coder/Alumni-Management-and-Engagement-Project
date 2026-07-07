package com.alumni.system.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DashboardStatsResponse {

    private long totalStudents;
    private long totalAlumni;
    private long totalEvents;
    private long upcomingEvents;
    private long totalJobPosts;
    private long openJobPosts;
    private long totalDonationsAmount;
    private long totalAnnouncements;

    /** Last N activities across the system (registrations, applications, donations, etc.). */
    private List<RecentActivityItem> recentActivities;

    /** Students/Alumni count grouped by department, for charting. */
    private List<DepartmentCount> studentsByDepartment;
    private List<DepartmentCount> alumniByDepartment;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class RecentActivityItem {
        private String type;          // e.g. "NEW_STUDENT", "EVENT_CREATED", "JOB_POSTED", "DONATION"
        private String description;
        private String timestamp;     // ISO string for simple frontend rendering
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class DepartmentCount {
        private String department;
        private long count;
    }
}

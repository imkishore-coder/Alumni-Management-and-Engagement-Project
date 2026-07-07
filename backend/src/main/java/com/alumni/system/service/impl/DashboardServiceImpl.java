package com.alumni.system.service.impl;

import com.alumni.system.dto.response.DashboardStatsResponse;
import com.alumni.system.dto.response.DashboardStatsResponse.DepartmentCount;
import com.alumni.system.dto.response.DashboardStatsResponse.RecentActivityItem;
import com.alumni.system.entity.Alumni;
import com.alumni.system.entity.Donation;
import com.alumni.system.entity.Job;
import com.alumni.system.entity.Student;
import com.alumni.system.enums.EventStatus;
import com.alumni.system.enums.JobStatus;
import com.alumni.system.enums.PaymentStatus;
import com.alumni.system.enums.RoleName;
import com.alumni.system.repository.*;
import com.alumni.system.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Aggregates statistics for the Admin Dashboard. Each count query is cheap
 * (single COUNT/SUM), and recent activity is built from the five most
 * recently created rows in each of Student/Alumni/Job/Donation, merged and
 * trimmed to the newest 10 overall — avoiding the need for a dedicated
 * activity-log table for this MVP scope.
 */
@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    private static final DateTimeFormatter TIMESTAMP_FORMAT = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
    private static final int RECENT_ACTIVITY_LIMIT = 10;
    private static final int RECENT_PER_SOURCE = 5;

    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final AlumniRepository alumniRepository;
    private final EventRepository eventRepository;
    private final JobRepository jobRepository;
    private final AnnouncementRepository announcementRepository;
    private final DonationRepository donationRepository;

    @Override
    @Transactional(readOnly = true)
    public DashboardStatsResponse getAdminDashboardStats() {

        long totalStudents = userRepository.countByRole_RoleName(RoleName.STUDENT);
        long totalAlumni = userRepository.countByRole_RoleName(RoleName.ALUMNI);
        long totalEvents = eventRepository.count();
        long upcomingEvents = eventRepository.countByStatus(EventStatus.UPCOMING);
        long totalJobPosts = jobRepository.count();
        long openJobPosts = jobRepository.countByStatus(JobStatus.OPEN);
        long totalAnnouncements = announcementRepository.countByIsActiveTrue();

        long totalDonationsAmount = donationRepository
                .sumAmountByStatus(PaymentStatus.SUCCESS)
                .longValue();

        return DashboardStatsResponse.builder()
                .totalStudents(totalStudents)
                .totalAlumni(totalAlumni)
                .totalEvents(totalEvents)
                .upcomingEvents(upcomingEvents)
                .totalJobPosts(totalJobPosts)
                .openJobPosts(openJobPosts)
                .totalDonationsAmount(totalDonationsAmount)
                .totalAnnouncements(totalAnnouncements)
                .recentActivities(buildRecentActivities())
                .studentsByDepartment(buildDepartmentCounts(studentRepository.countGroupedByDepartment()))
                .alumniByDepartment(buildDepartmentCounts(alumniRepository.countGroupedByDepartment()))
                .build();
    }

    private List<DepartmentCount> buildDepartmentCounts(List<Object[]> rows) {
        return rows.stream()
                .map(row -> DepartmentCount.builder()
                        .department((String) row[0])
                        .count((Long) row[1])
                        .build())
                .collect(Collectors.toList());
    }

    private List<RecentActivityItem> buildRecentActivities() {

        var recentStudentsPage = studentRepository.findAll(
                PageRequest.of(0, RECENT_PER_SOURCE, Sort.by("createdAt").descending()));
        var recentAlumniPage = alumniRepository.findAll(
                PageRequest.of(0, RECENT_PER_SOURCE, Sort.by("createdAt").descending()));
        var recentJobsPage = jobRepository.findAll(
                PageRequest.of(0, RECENT_PER_SOURCE, Sort.by("createdAt").descending()));
        var recentDonationsPage = donationRepository.findAll(
                PageRequest.of(0, RECENT_PER_SOURCE, Sort.by("donatedAt").descending()));

        Stream<RecentActivityItem> studentActivities = recentStudentsPage.getContent().stream()
                .map(this::toStudentActivity);
        Stream<RecentActivityItem> alumniActivities = recentAlumniPage.getContent().stream()
                .map(this::toAlumniActivity);
        Stream<RecentActivityItem> jobActivities = recentJobsPage.getContent().stream()
                .map(this::toJobActivity);
        Stream<RecentActivityItem> donationActivities = recentDonationsPage.getContent().stream()
                .map(this::toDonationActivity);

        return Stream.of(studentActivities, alumniActivities, jobActivities, donationActivities)
                .flatMap(s -> s)
                .sorted(Comparator.comparing(RecentActivityItem::getTimestamp).reversed())
                .limit(RECENT_ACTIVITY_LIMIT)
                .collect(Collectors.toList());
    }

    private RecentActivityItem toStudentActivity(Student student) {
        return RecentActivityItem.builder()
                .type("NEW_STUDENT")
                .description(student.getUser().getFirstName() + " " + student.getUser().getLastName()
                        + " joined as a student (" + student.getDepartment() + ")")
                .timestamp(safeFormat(student.getCreatedAt()))
                .build();
    }

    private RecentActivityItem toAlumniActivity(Alumni alumni) {
        return RecentActivityItem.builder()
                .type("NEW_ALUMNI")
                .description(alumni.getUser().getFirstName() + " " + alumni.getUser().getLastName()
                        + " joined as an alumnus" +
                        (alumni.getCurrentCompany() != null ? " (" + alumni.getCurrentCompany() + ")" : ""))
                .timestamp(safeFormat(alumni.getCreatedAt()))
                .build();
    }

    private RecentActivityItem toJobActivity(Job job) {
        return RecentActivityItem.builder()
                .type("JOB_POSTED")
                .description("New job posted: " + job.getTitle() + " at " + job.getCompanyName())
                .timestamp(safeFormat(job.getCreatedAt()))
                .build();
    }

    private RecentActivityItem toDonationActivity(Donation donation) {
        return RecentActivityItem.builder()
                .type("DONATION")
                .description((Boolean.TRUE.equals(donation.getIsAnonymous()) ? "An anonymous donor" :
                        donation.getDonor().getFirstName() + " " + donation.getDonor().getLastName())
                        + " donated " + donation.getCurrency() + " " + donation.getAmount())
                .timestamp(safeFormat(donation.getDonatedAt()))
                .build();
    }

    private String safeFormat(java.time.LocalDateTime dateTime) {
        return dateTime != null ? dateTime.format(TIMESTAMP_FORMAT) : "";
    }
}

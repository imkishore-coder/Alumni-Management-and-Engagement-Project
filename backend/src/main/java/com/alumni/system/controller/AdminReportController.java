package com.alumni.system.controller;

import com.alumni.system.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/admin/reports")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminReportController {

    private final ReportService reportService;

    @GetMapping("/students")
    public ResponseEntity<byte[]> downloadStudentReport() {
        return pdfResponse(reportService.generateStudentReport(), "student-report");
    }

    @GetMapping("/alumni")
    public ResponseEntity<byte[]> downloadAlumniReport() {
        return pdfResponse(reportService.generateAlumniReport(), "alumni-report");
    }

    @GetMapping("/events/{eventId}/attendance")
    public ResponseEntity<byte[]> downloadEventAttendanceReport(@PathVariable Long eventId) {
        return pdfResponse(
                reportService.generateEventAttendanceReport(eventId), "event-" + eventId + "-attendance-report");
    }

    @GetMapping("/jobs/{jobId}/applications")
    public ResponseEntity<byte[]> downloadJobApplicationsReport(@PathVariable Long jobId) {
        return pdfResponse(
                reportService.generateJobApplicationsReport(jobId), "job-" + jobId + "-applications-report");
    }

    @GetMapping("/donations")
    public ResponseEntity<byte[]> downloadDonationSummaryReport() {
        return pdfResponse(reportService.generateDonationSummaryReport(), "donation-summary-report");
    }

    private ResponseEntity<byte[]> pdfResponse(byte[] pdfBytes, String filenameBase) {
        String filename = filenameBase + "-" + LocalDate.now() + ".pdf";

        ContentDisposition disposition = ContentDisposition
                .attachment()
                .filename(filename)
                .build();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentDisposition(disposition);

        return ResponseEntity.ok()
                .headers(headers)
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdfBytes);
    }
}

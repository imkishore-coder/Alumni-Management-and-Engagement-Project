package com.alumni.system.service;

/**
 * Generates PDF reports for Admin use. Each method returns the raw PDF
 * bytes, which the controller streams back with the appropriate
 * Content-Disposition header for download — reports are generated on
 * demand, not cached or stored on disk.
 */
public interface ReportService {

    byte[] generateStudentReport();

    byte[] generateAlumniReport();

    byte[] generateEventAttendanceReport(Long eventId);

    byte[] generateJobApplicationsReport(Long jobId);

    byte[] generateDonationSummaryReport();
}

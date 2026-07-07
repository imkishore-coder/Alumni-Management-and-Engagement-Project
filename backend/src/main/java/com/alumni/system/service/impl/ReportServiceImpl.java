package com.alumni.system.service.impl;

import com.alumni.system.service.ReportService;
import com.alumni.system.entity.*;
import com.alumni.system.exception.ResourceNotFoundException;
import com.alumni.system.repository.*;
import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Generates PDF reports using iText 7 (Core). Each report builds an
 * in-memory PDF (no temp files on disk) and returns it as a byte array for
 * the controller to stream directly to the client.
 * <p>
 * Reports are built directly against repositories rather than the
 * paginated *Service classes — admin reports are expected to cover the
 * full dataset (or a bounded "first N" for very large tables), not a single
 * UI page of results.
 */
@Service
@RequiredArgsConstructor
public class ReportServiceImpl implements ReportService {

    private static final DateTimeFormatter TIMESTAMP_FORMAT = DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a");

    /** Hard cap on rows per report to keep generation time and PDF size reasonable for very large institutions. */
    private static final int MAX_REPORT_ROWS = 2000;

    private final StudentRepository studentRepository;
    private final AlumniRepository alumniRepository;
    private final EventRepository eventRepository;
    private final EventRegistrationRepository eventRegistrationRepository;
    private final JobRepository jobRepository;
    private final JobApplicationRepository jobApplicationRepository;
    private final DonationRepository donationRepository;

    @Override
    @Transactional(readOnly = true)
    public byte[] generateStudentReport() {
        List<Student> students = studentRepository.findAll(
                PageRequest.of(0, MAX_REPORT_ROWS, Sort.by("studentId").ascending())).getContent();

        return buildPdf("Student Directory Report", doc -> {
            Table table = newTable(5, "Name", "Email", "Department", "Year", "Roll No.");
            for (Student s : students) {
                User u = s.getUser();
                table.addCell(dataCell(u.getFirstName() + " " + u.getLastName()));
                table.addCell(dataCell(u.getEmail()));
                table.addCell(dataCell(s.getDepartment()));
                table.addCell(dataCell(s.getCurrentYear() != null ? String.valueOf(s.getCurrentYear()) : "-"));
                table.addCell(dataCell(s.getRollNumber() != null ? s.getRollNumber() : "-"));
            }
            doc.add(new Paragraph("Total Students: " + students.size()).setBold());
            doc.add(table);
        });
    }

    @Override
    @Transactional(readOnly = true)
    public byte[] generateAlumniReport() {
        List<Alumni> alumniList = alumniRepository.findAll(
                PageRequest.of(0, MAX_REPORT_ROWS, Sort.by("alumniId").ascending())).getContent();

        return buildPdf("Alumni Directory Report", doc -> {
            Table table = newTable(5, "Name", "Email", "Department", "Grad. Year", "Company");
            for (Alumni a : alumniList) {
                User u = a.getUser();
                table.addCell(dataCell(u.getFirstName() + " " + u.getLastName()));
                table.addCell(dataCell(u.getEmail()));
                table.addCell(dataCell(a.getDepartment()));
                table.addCell(dataCell(a.getGraduationYear() != null ? a.getGraduationYear().toString() : "-"));
                table.addCell(dataCell(a.getCurrentCompany() != null ? a.getCurrentCompany() : "-"));
            }
            doc.add(new Paragraph("Total Alumni: " + alumniList.size()).setBold());
            doc.add(table);
        });
    }

    @Override
    @Transactional(readOnly = true)
    public byte[] generateEventAttendanceReport(Long eventId) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Event", "id", eventId));

        List<EventRegistration> registrations = eventRegistrationRepository
                .findByEvent_EventId(eventId, PageRequest.of(0, MAX_REPORT_ROWS, Sort.by("registrationDate").ascending()))
                .getContent();

        return buildPdf("Event Attendance Report: " + event.getTitle(), doc -> {
            doc.add(new Paragraph("Event Date: " + formatOrDash(event.getStartDatetime())));
            doc.add(new Paragraph("Venue: " + (event.getVenue() != null ? event.getVenue() : "Online")));
            doc.add(new Paragraph(" "));

            Table table = newTable(4, "Name", "Email", "Role", "Attendance Status");
            for (EventRegistration reg : registrations) {
                User u = reg.getUser();
                table.addCell(dataCell(u.getFirstName() + " " + u.getLastName()));
                table.addCell(dataCell(u.getEmail()));
                table.addCell(dataCell(u.getRole().getRoleName().name()));
                table.addCell(dataCell(reg.getAttendanceStatus().name()));
            }
            doc.add(new Paragraph("Total Registrations: " + registrations.size()).setBold());
            doc.add(table);
        });
    }

    @Override
    @Transactional(readOnly = true)
    public byte[] generateJobApplicationsReport(Long jobId) {
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job", "id", jobId));

        List<JobApplication> applications = jobApplicationRepository
                .findByJob_JobId(jobId, PageRequest.of(0, MAX_REPORT_ROWS, Sort.by("appliedAt").ascending()))
                .getContent();

        return buildPdf("Job Applications Report: " + job.getTitle() + " @ " + job.getCompanyName(), doc -> {
            Table table = newTable(4, "Applicant", "Email", "Status", "Applied On");
            for (JobApplication app : applications) {
                User u = app.getStudent();
                table.addCell(dataCell(u.getFirstName() + " " + u.getLastName()));
                table.addCell(dataCell(u.getEmail()));
                table.addCell(dataCell(app.getStatus().name()));
                table.addCell(dataCell(formatOrDash(app.getAppliedAt())));
            }
            doc.add(new Paragraph("Total Applicants: " + applications.size()).setBold());
            doc.add(table);
        });
    }

    @Override
    @Transactional(readOnly = true)
    public byte[] generateDonationSummaryReport() {
        List<Donation> donations = donationRepository.findAllByOrderByDonatedAtDesc(
                PageRequest.of(0, MAX_REPORT_ROWS)).getContent();

        BigDecimal total = donations.stream()
                .map(Donation::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return buildPdf("Donation Summary Report", doc -> {
            doc.add(new Paragraph("Total Donations Recorded: " + donations.size()).setBold());
            doc.add(new Paragraph("Total Amount: " + total).setBold());
            doc.add(new Paragraph(" "));

            Table table = newTable(5, "Donor", "Amount", "Currency", "Purpose", "Date");
            for (Donation d : donations) {
                String donorName = Boolean.TRUE.equals(d.getIsAnonymous())
                        ? "Anonymous"
                        : d.getDonor().getFirstName() + " " + d.getDonor().getLastName();
                table.addCell(dataCell(donorName));
                table.addCell(dataCell(d.getAmount().toString()));
                table.addCell(dataCell(d.getCurrency()));
                table.addCell(dataCell(d.getPurpose() != null ? d.getPurpose() : "-"));
                table.addCell(dataCell(formatOrDash(d.getDonatedAt())));
            }
            doc.add(table);
        });
    }

    // ------------------------------------------------------------------
    // Shared PDF-building helpers
    // ------------------------------------------------------------------

    @FunctionalInterface
    private interface DocBuilder {
        void build(Document doc);
    }

    private byte[] buildPdf(String title, DocBuilder builder) {
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

        try (PdfWriter writer = new PdfWriter(outputStream);
             PdfDocument pdfDoc = new PdfDocument(writer);
             Document document = new Document(pdfDoc)) {

            document.add(new Paragraph(title)
                    .setBold()
                    .setFontSize(18)
                    .setTextAlignment(TextAlignment.CENTER));
            document.add(new Paragraph("Generated: " + LocalDateTime.now().format(TIMESTAMP_FORMAT))
                    .setFontSize(9)
                    .setTextAlignment(TextAlignment.CENTER)
                    .setFontColor(ColorConstants.GRAY));
            document.add(new Paragraph(" "));

            builder.build(document);

            // No explicit document.close() here — the try-with-resources
            // block closes writer/pdfDoc/document (in reverse declaration
            // order) as soon as this block exits, which flushes all content
            // into outputStream. Only after that do we read from it below,
            // guaranteeing the buffer is complete and not truncated.
        } catch (Exception ex) {
            throw new RuntimeException("Failed to generate PDF report: " + ex.getMessage(), ex);
        }

        return outputStream.toByteArray();
    }

    private Table newTable(int columns, String... headers) {
        Table table = new Table(UnitValue.createPercentArray(columns)).useAllAvailableWidth();
        for (String header : headers) {
            Cell headerCell = new Cell()
                    .add(new Paragraph(header).setBold())
                    .setBackgroundColor(ColorConstants.LIGHT_GRAY);
            table.addHeaderCell(headerCell);
        }
        return table;
    }

    private Cell dataCell(String text) {
        return new Cell().add(new Paragraph(text != null ? text : "-"));
    }

    private String formatOrDash(LocalDateTime dateTime) {
        return dateTime != null ? dateTime.format(TIMESTAMP_FORMAT) : "-";
    }
}

package com.alumni.system.service.impl;

import com.alumni.system.service.EmailService;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender mailSender;

    @Value("${app.mail.from}")
    private String fromAddress;

    @Value("${app.frontend.base-url}")
    private String frontendBaseUrl;

    @Override
    @Async
    public void sendVerificationEmail(String toEmail, String firstName, String verificationToken) {
        String link = frontendBaseUrl + "/verify-email.html?token=" + verificationToken;
        String body = "Hi " + firstName + ",<br><br>"
                + "Welcome to the Alumni Management System! Please verify your email by clicking the link below:<br>"
                + "<a href=\"" + link + "\">Verify My Email</a><br><br>"
                + "If you did not create this account, please ignore this email.";
        sendHtmlEmail(toEmail, "Verify your Alumni Management System account", body);
    }

    @Override
    @Async
    public void sendPasswordResetEmail(String toEmail, String firstName, String resetToken) {
        String link = frontendBaseUrl + "/reset-password.html?token=" + resetToken;
        String body = "Hi " + firstName + ",<br><br>"
                + "We received a request to reset your password. This link is valid for 30 minutes:<br>"
                + "<a href=\"" + link + "\">Reset My Password</a><br><br>"
                + "If you did not request this, you can safely ignore this email — your password will remain unchanged.";
        sendHtmlEmail(toEmail, "Reset your Alumni Management System password", body);
    }

    @Override
    @Async
    public void sendWelcomeEmail(String toEmail, String firstName) {
        String body = "Hi " + firstName + ",<br><br>"
                + "Your account is verified and ready to go. Log in to explore events, job opportunities, "
                + "and connect with the alumni network.";
        sendHtmlEmail(toEmail, "Welcome to the Alumni Management System", body);
    }

    private void sendHtmlEmail(String to, String subject, String htmlBody) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);
            helper.setFrom(fromAddress);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(htmlBody, true);
            mailSender.send(message);
        } catch (MessagingException | org.springframework.mail.MailException ex) {
            // Email is documented as optional in this system. A misconfigured
            // or absent SMTP server should never block registration, login,
            // or password reset flows — it should only mean the user doesn't
            // receive the (nice-to-have) notification email.
            log.warn("Failed to send email to {}: {}", to, ex.getMessage());
        }
    }
}

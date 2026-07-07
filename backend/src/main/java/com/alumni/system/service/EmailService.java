package com.alumni.system.service;

/**
 * Sends transactional emails. Implementation uses Spring Mail (SMTP) and
 * runs asynchronously so the calling HTTP request doesn't wait on SMTP
 * round-trip time.
 * <p>
 * Email verification is optional per the spec — if mail is not configured,
 * the implementation logs a warning and no-ops rather than failing
 * registration/login flows.
 */
public interface EmailService {

    void sendVerificationEmail(String toEmail, String firstName, String verificationToken);

    void sendPasswordResetEmail(String toEmail, String firstName, String resetToken);

    void sendWelcomeEmail(String toEmail, String firstName);
}

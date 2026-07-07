package com.alumni.system;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Entry point for the Alumni Management System backend.
 * <p>
 * {@code @EnableAsync} supports non-blocking operations such as sending
 * verification/reset emails without delaying the HTTP response.
 * {@code @EnableScheduling} supports background jobs such as auto-expiring
 * job postings past their application deadline or marking past events as
 * COMPLETED.
 */
@SpringBootApplication
@EnableAsync
@EnableScheduling
public class AlumniManagementSystemApplication {

    public static void main(String[] args) {
        SpringApplication.run(AlumniManagementSystemApplication.class, args);
    }
}

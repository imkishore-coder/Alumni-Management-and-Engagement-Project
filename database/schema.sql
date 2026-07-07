-- ============================================================================
-- ALUMNI MANAGEMENT SYSTEM - DATABASE SCHEMA
-- Database: MySQL 8.0+
-- Author: Alumni Management System Team
-- Description: Complete schema with tables, constraints, indexes, and seed data
-- ============================================================================

DROP DATABASE IF EXISTS alumni_management_system;
CREATE DATABASE alumni_management_system
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE alumni_management_system;

SET FOREIGN_KEY_CHECKS = 0;

-- ============================================================================
-- TABLE: roles
-- Stores the three system roles: ADMIN, STUDENT, ALUMNI
-- ============================================================================
CREATE TABLE roles (
    role_id     BIGINT AUTO_INCREMENT PRIMARY KEY,
    role_name   VARCHAR(30) NOT NULL UNIQUE,
    description VARCHAR(255),
    created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- ============================================================================
-- TABLE: users
-- Core authentication table. Every Admin/Student/Alumni has a row here.
-- ============================================================================
CREATE TABLE users (
    user_id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    first_name          VARCHAR(50)  NOT NULL,
    last_name           VARCHAR(50)  NOT NULL,
    email               VARCHAR(120) NOT NULL UNIQUE,
    password            VARCHAR(255) NOT NULL,           -- BCrypt hash
    phone_number        VARCHAR(20),
    profile_picture_url VARCHAR(255) DEFAULT NULL,
    role_id             BIGINT NOT NULL,
    is_active           BOOLEAN DEFAULT TRUE,
    is_email_verified   BOOLEAN DEFAULT FALSE,
    verification_token  VARCHAR(255) DEFAULT NULL,
    reset_token         VARCHAR(255) DEFAULT NULL,
    reset_token_expiry  TIMESTAMP NULL DEFAULT NULL,
    last_login          TIMESTAMP NULL DEFAULT NULL,
    created_at          TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at          TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_users_role FOREIGN KEY (role_id) REFERENCES roles(role_id)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT chk_users_email CHECK (email LIKE '%@%.%')
) ENGINE=InnoDB;

CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_users_role ON users(role_id);
CREATE INDEX idx_users_active ON users(is_active);

-- ============================================================================
-- TABLE: students
-- Extended profile for users with role = STUDENT
-- ============================================================================
CREATE TABLE students (
    student_id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id               BIGINT NOT NULL UNIQUE,
    roll_number           VARCHAR(30) UNIQUE,
    department            VARCHAR(100) NOT NULL,
    course                VARCHAR(100),
    current_year          INT,
    expected_graduation_year YEAR,
    cgpa                  DECIMAL(4,2),
    skills                TEXT,                          -- comma-separated or JSON
    bio                   TEXT,
    linkedin_url          VARCHAR(255),
    github_url            VARCHAR(255),
    profile_completion_pct INT DEFAULT 0,
    created_at            TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at            TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_students_user FOREIGN KEY (user_id) REFERENCES users(user_id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT chk_students_year CHECK (current_year BETWEEN 1 AND 6),
    CONSTRAINT chk_students_completion CHECK (profile_completion_pct BETWEEN 0 AND 100)
) ENGINE=InnoDB;

CREATE INDEX idx_students_department ON students(department);
CREATE INDEX idx_students_grad_year ON students(expected_graduation_year);

-- ============================================================================
-- TABLE: alumni
-- Extended profile for users with role = ALUMNI
-- ============================================================================
CREATE TABLE alumni (
    alumni_id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id             BIGINT NOT NULL UNIQUE,
    roll_number         VARCHAR(30),
    department          VARCHAR(100) NOT NULL,
    course              VARCHAR(100),
    graduation_year     YEAR NOT NULL,
    current_company     VARCHAR(150),
    job_title            VARCHAR(150),
    years_of_experience  DECIMAL(4,1) DEFAULT 0,
    industry             VARCHAR(100),
    skills                TEXT,
    bio                   TEXT,
    linkedin_url          VARCHAR(255),
    github_url            VARCHAR(255),
    is_mentor             BOOLEAN DEFAULT FALSE,
    mentor_bio            TEXT,
    is_verified           BOOLEAN DEFAULT FALSE,
    created_at            TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at            TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_alumni_user FOREIGN KEY (user_id) REFERENCES users(user_id)
        ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE INDEX idx_alumni_department ON alumni(department);
CREATE INDEX idx_alumni_grad_year ON alumni(graduation_year);
CREATE INDEX idx_alumni_mentor ON alumni(is_mentor);
CREATE INDEX idx_alumni_company ON alumni(current_company);

-- ============================================================================
-- TABLE: connections
-- Networking: student/alumni connection requests
-- ============================================================================
CREATE TABLE connections (
    connection_id   BIGINT AUTO_INCREMENT PRIMARY KEY,
    requester_id    BIGINT NOT NULL,
    receiver_id     BIGINT NOT NULL,
    status          ENUM('PENDING','ACCEPTED','REJECTED') DEFAULT 'PENDING',
    message         VARCHAR(500),
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_conn_requester FOREIGN KEY (requester_id) REFERENCES users(user_id) ON DELETE CASCADE,
    CONSTRAINT fk_conn_receiver FOREIGN KEY (receiver_id) REFERENCES users(user_id) ON DELETE CASCADE,
    CONSTRAINT uq_connection_pair UNIQUE (requester_id, receiver_id),
    CONSTRAINT chk_conn_not_self CHECK (requester_id <> receiver_id)
) ENGINE=InnoDB;

CREATE INDEX idx_conn_receiver_status ON connections(receiver_id, status);

-- ============================================================================
-- TABLE: events
-- ============================================================================
CREATE TABLE events (
    event_id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    title            VARCHAR(200) NOT NULL,
    description      TEXT,
    event_type       ENUM('WEBINAR','REUNION','WORKSHOP','NETWORKING','SEMINAR','OTHER') DEFAULT 'OTHER',
    venue            VARCHAR(255),
    is_online        BOOLEAN DEFAULT FALSE,
    meeting_link     VARCHAR(255),
    start_datetime   DATETIME NOT NULL,
    end_datetime     DATETIME NOT NULL,
    max_attendees    INT DEFAULT NULL,
    banner_image_url VARCHAR(255),
    status           ENUM('UPCOMING','ONGOING','COMPLETED','CANCELLED') DEFAULT 'UPCOMING',
    created_by       BIGINT DEFAULT NULL,
    created_at       TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at       TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_events_creator FOREIGN KEY (created_by) REFERENCES users(user_id) ON DELETE SET NULL,
    CONSTRAINT chk_events_dates CHECK (end_datetime >= start_datetime)
) ENGINE=InnoDB;

CREATE INDEX idx_events_start ON events(start_datetime);
CREATE INDEX idx_events_status ON events(status);
CREATE INDEX idx_events_type ON events(event_type);

-- ============================================================================
-- TABLE: event_registrations
-- ============================================================================
CREATE TABLE event_registrations (
    registration_id   BIGINT AUTO_INCREMENT PRIMARY KEY,
    event_id          BIGINT NOT NULL,
    user_id           BIGINT NOT NULL,
    registration_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    attendance_status ENUM('REGISTERED','ATTENDED','NO_SHOW','CANCELLED') DEFAULT 'REGISTERED',
    checked_in_at     TIMESTAMP NULL DEFAULT NULL,
    CONSTRAINT fk_eventreg_event FOREIGN KEY (event_id) REFERENCES events(event_id) ON DELETE CASCADE,
    CONSTRAINT fk_eventreg_user FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    CONSTRAINT uq_event_user UNIQUE (event_id, user_id)
) ENGINE=InnoDB;

CREATE INDEX idx_eventreg_event ON event_registrations(event_id);
CREATE INDEX idx_eventreg_user ON event_registrations(user_id);
CREATE INDEX idx_eventreg_status ON event_registrations(attendance_status);

-- ============================================================================
-- TABLE: jobs
-- Posted by Alumni or Admin
-- ============================================================================
CREATE TABLE jobs (
    job_id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    title             VARCHAR(200) NOT NULL,
    company_name      VARCHAR(150) NOT NULL,
    job_type          ENUM('FULL_TIME','PART_TIME','INTERNSHIP','CONTRACT','REMOTE') DEFAULT 'FULL_TIME',
    location          VARCHAR(150),
    description       TEXT NOT NULL,
    requirements      TEXT,
    min_experience    DECIMAL(4,1) DEFAULT 0,
    salary_range      VARCHAR(100),
    application_deadline DATE,
    posted_by         BIGINT NOT NULL,
    status            ENUM('OPEN','CLOSED','EXPIRED') DEFAULT 'OPEN',
    created_at        TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at        TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_jobs_poster FOREIGN KEY (posted_by) REFERENCES users(user_id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE INDEX idx_jobs_status ON jobs(status);
CREATE INDEX idx_jobs_poster ON jobs(posted_by);
CREATE INDEX idx_jobs_company ON jobs(company_name);
CREATE INDEX idx_jobs_deadline ON jobs(application_deadline);

-- ============================================================================
-- TABLE: job_applications
-- ============================================================================
CREATE TABLE job_applications (
    application_id   BIGINT AUTO_INCREMENT PRIMARY KEY,
    job_id           BIGINT NOT NULL,
    student_id       BIGINT NOT NULL,
    resume_url       VARCHAR(255),
    cover_letter     TEXT,
    status           ENUM('APPLIED','UNDER_REVIEW','SHORTLISTED','REJECTED','SELECTED') DEFAULT 'APPLIED',
    applied_at       TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at       TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_jobapp_job FOREIGN KEY (job_id) REFERENCES jobs(job_id) ON DELETE CASCADE,
    CONSTRAINT fk_jobapp_student FOREIGN KEY (student_id) REFERENCES users(user_id) ON DELETE CASCADE,
    CONSTRAINT uq_job_student UNIQUE (job_id, student_id)
) ENGINE=InnoDB;

CREATE INDEX idx_jobapp_job ON job_applications(job_id);
CREATE INDEX idx_jobapp_student ON job_applications(student_id);
CREATE INDEX idx_jobapp_status ON job_applications(status);

-- ============================================================================
-- TABLE: announcements
-- ============================================================================
CREATE TABLE announcements (
    announcement_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title           VARCHAR(200) NOT NULL,
    content         TEXT NOT NULL,
    target_audience ENUM('ALL','STUDENTS','ALUMNI','ADMIN') DEFAULT 'ALL',
    priority        ENUM('LOW','NORMAL','HIGH','URGENT') DEFAULT 'NORMAL',
    posted_by       BIGINT NOT NULL,
    is_active       BOOLEAN DEFAULT TRUE,
    expires_at      TIMESTAMP NULL DEFAULT NULL,
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_announce_poster FOREIGN KEY (posted_by) REFERENCES users(user_id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE INDEX idx_announce_audience ON announcements(target_audience);
CREATE INDEX idx_announce_active ON announcements(is_active);
CREATE INDEX idx_announce_created ON announcements(created_at);

-- ============================================================================
-- TABLE: mentorships
-- ============================================================================
CREATE TABLE mentorships (
    mentorship_id   BIGINT AUTO_INCREMENT PRIMARY KEY,
    mentor_id       BIGINT NOT NULL,       -- alumni user_id
    student_id      BIGINT NOT NULL,       -- student user_id
    topic           VARCHAR(200),
    status          ENUM('REQUESTED','ACTIVE','COMPLETED','DECLINED') DEFAULT 'REQUESTED',
    request_message TEXT,
    started_at      TIMESTAMP NULL DEFAULT NULL,
    ended_at        TIMESTAMP NULL DEFAULT NULL,
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_mentor_alumni FOREIGN KEY (mentor_id) REFERENCES users(user_id) ON DELETE CASCADE,
    CONSTRAINT fk_mentor_student FOREIGN KEY (student_id) REFERENCES users(user_id) ON DELETE CASCADE,
    CONSTRAINT uq_mentor_student_topic UNIQUE (mentor_id, student_id, topic)
) ENGINE=InnoDB;

CREATE INDEX idx_mentorship_mentor ON mentorships(mentor_id);
CREATE INDEX idx_mentorship_student ON mentorships(student_id);
CREATE INDEX idx_mentorship_status ON mentorships(status);

-- ============================================================================
-- TABLE: mentorship_questions
-- Students ask questions within an active mentorship
-- ============================================================================
CREATE TABLE mentorship_questions (
    question_id     BIGINT AUTO_INCREMENT PRIMARY KEY,
    mentorship_id   BIGINT NOT NULL,
    question_text   TEXT NOT NULL,
    answer_text     TEXT,
    answered_at     TIMESTAMP NULL DEFAULT NULL,
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_question_mentorship FOREIGN KEY (mentorship_id) REFERENCES mentorships(mentorship_id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE INDEX idx_question_mentorship ON mentorship_questions(mentorship_id);

-- ============================================================================
-- TABLE: donations
-- ============================================================================
CREATE TABLE donations (
    donation_id      BIGINT AUTO_INCREMENT PRIMARY KEY,
    donor_id         BIGINT NOT NULL,        -- alumni or any user
    amount           DECIMAL(12,2) NOT NULL,
    currency         VARCHAR(10) DEFAULT 'INR',
    purpose          VARCHAR(255),
    payment_method   VARCHAR(50),
    transaction_ref  VARCHAR(120) UNIQUE,
    payment_status   ENUM('PENDING','SUCCESS','FAILED','REFUNDED') DEFAULT 'PENDING',
    is_anonymous     BOOLEAN DEFAULT FALSE,
    donated_at       TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_donations_donor FOREIGN KEY (donor_id) REFERENCES users(user_id) ON DELETE CASCADE,
    CONSTRAINT chk_donation_amount CHECK (amount > 0)
) ENGINE=InnoDB;

CREATE INDEX idx_donations_donor ON donations(donor_id);
CREATE INDEX idx_donations_status ON donations(payment_status);
CREATE INDEX idx_donations_date ON donations(donated_at);

-- ============================================================================
-- TABLE: notifications
-- ============================================================================
CREATE TABLE notifications (
    notification_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id         BIGINT NOT NULL,
    title           VARCHAR(200) NOT NULL,
    message         TEXT NOT NULL,
    type            ENUM('INFO','SUCCESS','WARNING','ERROR') DEFAULT 'INFO',
    reference_type  VARCHAR(50),     -- e.g. 'EVENT','JOB','CONNECTION','MENTORSHIP'
    reference_id    BIGINT,
    is_read         BOOLEAN DEFAULT FALSE,
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_notifications_user FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE INDEX idx_notifications_user_read ON notifications(user_id, is_read);
CREATE INDEX idx_notifications_created ON notifications(created_at);

SET FOREIGN_KEY_CHECKS = 1;

-- ============================================================================
-- SEED DATA
-- ============================================================================

-- Roles
INSERT INTO roles (role_name, description) VALUES
('ADMIN', 'System administrator with full access'),
('STUDENT', 'Current student of the institution'),
('ALUMNI', 'Graduated alumni of the institution');

-- Users
-- IMPORTANT — READ BEFORE RUNNING:
-- All seed users below use the password placeholder 'BCRYPT_HASH_PLACEHOLDER'.
-- I have NOT hand-written a BCrypt hash here because a hash typed without
-- actually running BCrypt cannot be verified as correct, and an invalid hash
-- would silently lock you out of every seed account with no useful error
-- message (BCryptPasswordEncoder.matches() just returns false).
--
-- Instead, generate the real hash in one step once the backend module is set
-- up (Module 2), using the included helper class:
--   backend/src/main/java/com/alumni/system/util/PasswordHashGenerator.java
-- Run it with: mvn compile exec:java -Dexec.mainClass="com.alumni.system.util.PasswordHashGenerator"
-- It prints a verified BCrypt hash for the password "Password@123" (or any
-- password you pass as an argument). Copy that output and replace every
-- occurrence of BCRYPT_HASH_PLACEHOLDER below with it before running this
-- script, or simply run the UPDATE statement at the bottom of this file.
INSERT INTO users (first_name, last_name, email, password, phone_number, role_id, is_active, is_email_verified) VALUES
('System', 'Admin', 'admin@alumnisystem.com', 'BCRYPT_HASH_PLACEHOLDER', '9999900000', 1, TRUE, TRUE),
('Rahul', 'Sharma', 'rahul.sharma@student.edu', 'BCRYPT_HASH_PLACEHOLDER', '9876500001', 2, TRUE, TRUE),
('Priya', 'Verma', 'priya.verma@student.edu', 'BCRYPT_HASH_PLACEHOLDER', '9876500002', 2, TRUE, TRUE),
('Aman', 'Gupta', 'aman.gupta@student.edu', 'BCRYPT_HASH_PLACEHOLDER', '9876500003', 2, TRUE, FALSE),
('Sneha', 'Iyer', 'sneha.iyer@alumni.edu', 'BCRYPT_HASH_PLACEHOLDER', '9876600001', 3, TRUE, TRUE),
('Vikram', 'Singh', 'vikram.singh@alumni.edu', 'BCRYPT_HASH_PLACEHOLDER', '9876600002', 3, TRUE, TRUE),
('Anjali', 'Nair', 'anjali.nair@alumni.edu', 'BCRYPT_HASH_PLACEHOLDER', '9876600003', 3, TRUE, TRUE);

-- Students
INSERT INTO students (user_id, roll_number, department, course, current_year, expected_graduation_year, cgpa, skills, bio, profile_completion_pct) VALUES
(2, 'CS2022001', 'Computer Science', 'B.Tech', 3, 2027, 8.50, 'Java,Spring Boot,React,MySQL', 'Aspiring backend developer passionate about distributed systems.', 70),
(3, 'EC2022014', 'Electronics', 'B.Tech', 3, 2027, 9.10, 'Embedded C,VLSI,Python', 'Interested in embedded systems and IoT.', 55),
(4, 'CS2023045', 'Computer Science', 'B.Tech', 2, 2028, 7.80, 'Python,Data Analysis', 'Exploring data science and machine learning.', 40);

-- Alumni
INSERT INTO alumni (user_id, roll_number, department, course, graduation_year, current_company, job_title, years_of_experience, industry, skills, bio, is_mentor, mentor_bio, is_verified) VALUES
(5, 'CS2016003', 'Computer Science', 'B.Tech', 2020, 'Google', 'Senior Software Engineer', 6.0, 'Information Technology', 'Java,Distributed Systems,Kubernetes', 'Working on large-scale backend infrastructure.', TRUE, 'Happy to mentor students interested in backend engineering and system design.', TRUE),
(6, 'ME2014022', 'Mechanical', 'B.Tech', 2018, 'Tata Motors', 'Design Engineer', 8.0, 'Automotive', 'CAD,Product Design', 'Leading EV powertrain design projects.', TRUE, 'Mentoring in mechanical design and product engineering.', TRUE),
(7, 'CS2017011', 'Computer Science', 'B.Tech', 2021, 'Microsoft', 'Product Manager', 5.0, 'Information Technology', 'Product Strategy,Agile,SQL', 'Building cloud productivity tools.', FALSE, NULL, TRUE);

-- Events
INSERT INTO events (title, description, event_type, venue, is_online, meeting_link, start_datetime, end_datetime, max_attendees, status, created_by) VALUES
('Annual Alumni Reunion 2026', 'A grand reunion bringing together alumni from all batches.', 'REUNION', 'Main Campus Auditorium', FALSE, NULL, '2026-12-20 10:00:00', '2026-12-20 18:00:00', 500, 'UPCOMING', 1),
('Career in Cloud Computing - Webinar', 'Industry experts discuss career paths in cloud computing.', 'WEBINAR', NULL, TRUE, 'https://meet.example.com/cloud-webinar', '2026-07-15 17:00:00', '2026-07-15 19:00:00', 200, 'UPCOMING', 5),
('Resume Building Workshop', 'Hands-on workshop for final year students on resume building.', 'WORKSHOP', 'Seminar Hall B', FALSE, NULL, '2026-07-05 14:00:00', '2026-07-05 16:30:00', 100, 'UPCOMING', 1);

-- Event Registrations
INSERT INTO event_registrations (event_id, user_id, attendance_status) VALUES
(2, 2, 'REGISTERED'),
(2, 3, 'REGISTERED'),
(3, 2, 'REGISTERED'),
(3, 4, 'REGISTERED'),
(1, 5, 'REGISTERED'),
(1, 6, 'REGISTERED');

-- Jobs
INSERT INTO jobs (title, company_name, job_type, location, description, requirements, min_experience, salary_range, application_deadline, posted_by, status) VALUES
('Software Engineer - Backend', 'Google', 'FULL_TIME', 'Bengaluru, India', 'Work on scalable backend services powering Google products.', 'B.Tech in CS/IT, strong DSA, Java or Go experience.', 0.0, '18-25 LPA', '2026-08-30', 5, 'OPEN'),
('Mechanical Design Intern', 'Tata Motors', 'INTERNSHIP', 'Pune, India', 'Assist in EV powertrain CAD design and simulation.', 'Mechanical Engineering student, CAD proficiency.', 0.0, '25,000/month', '2026-07-25', 6, 'OPEN'),
('Associate Product Manager', 'Microsoft', 'FULL_TIME', 'Hyderabad, India', 'Drive product roadmap for cloud productivity tools.', '0-2 years experience, strong analytical skills.', 0.0, '20-28 LPA', '2026-09-10', 7, 'OPEN');

-- Job Applications
INSERT INTO job_applications (job_id, student_id, cover_letter, status) VALUES
(1, 2, 'I am excited to apply for the Backend Engineer role given my strong foundation in Java and Spring Boot.', 'APPLIED'),
(2, 3, 'I would love to contribute to EV design projects as part of my internship.', 'UNDER_REVIEW');

-- Announcements
INSERT INTO announcements (title, content, target_audience, priority, posted_by) VALUES
('Welcome to the New Alumni Portal', 'We are excited to launch our new Alumni Management System. Explore networking, events, and job opportunities!', 'ALL', 'HIGH', 1),
('Final Year Placement Drive', 'Placement drive registrations are now open for final year students. Please update your profiles.', 'STUDENTS', 'URGENT', 1),
('Alumni Meet Registration Open', 'Register now for the Annual Alumni Reunion 2026.', 'ALUMNI', 'NORMAL', 1);

-- Mentorships
INSERT INTO mentorships (mentor_id, student_id, topic, status, request_message, started_at) VALUES
(5, 2, 'Backend Engineering Career Path', 'ACTIVE', 'I would love guidance on becoming a backend engineer at a product company.', '2026-06-01 10:00:00'),
(6, 3, 'Mechanical Design Careers', 'REQUESTED', 'Interested in learning about automotive design careers.', NULL);

-- Mentorship Questions
INSERT INTO mentorship_questions (mentorship_id, question_text, answer_text, answered_at) VALUES
(1, 'What skills should I focus on for a backend role at a product company?', 'Focus on data structures, system design fundamentals, and get comfortable with at least one cloud platform.', '2026-06-02 09:00:00'),
(1, 'How important are open source contributions?', NULL, NULL);

-- Donations
INSERT INTO donations (donor_id, amount, currency, purpose, payment_method, transaction_ref, payment_status, is_anonymous) VALUES
(5, 5000.00, 'INR', 'Scholarship Fund', 'UPI', 'TXN20260601001', 'SUCCESS', FALSE),
(6, 10000.00, 'INR', 'Infrastructure Development', 'Credit Card', 'TXN20260602002', 'SUCCESS', FALSE),
(7, 2500.00, 'INR', 'General Fund', 'Net Banking', 'TXN20260603003', 'SUCCESS', TRUE);

-- Notifications
INSERT INTO notifications (user_id, title, message, type, reference_type, reference_id, is_read) VALUES
(2, 'Application Submitted', 'Your application for Software Engineer - Backend at Google has been submitted.', 'SUCCESS', 'JOB', 1, FALSE),
(3, 'Mentorship Request Sent', 'Your mentorship request to Vikram Singh has been sent.', 'INFO', 'MENTORSHIP', 2, FALSE),
(5, 'New Mentee Request', 'Rahul Sharma has started a mentorship session with you.', 'INFO', 'MENTORSHIP', 1, TRUE);

-- ============================================================================
-- AFTER GENERATING YOUR REAL BCRYPT HASH (see instructions above), run:
--
--   UPDATE users SET password = 'PASTE_YOUR_GENERATED_HASH_HERE'
--   WHERE password = 'BCRYPT_HASH_PLACEHOLDER';
--
-- This updates all seed accounts to use the same working password at once.
-- ============================================================================

-- ============================================================================
-- END OF SCRIPT
-- ============================================================================

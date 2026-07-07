# Entity-Relationship Diagram

Generated directly from `database/schema.sql` — every table and foreign key below matches that file exactly. Renders natively on GitHub and in any Mermaid-compatible viewer (e.g. the [Mermaid Live Editor](https://mermaid.live)).

```mermaid
erDiagram
    ROLES ||--o{ USERS : "has"
    USERS ||--o| STUDENTS : "extends to"
    USERS ||--o| ALUMNI : "extends to"
    USERS ||--o{ CONNECTIONS : "requests (as requester)"
    USERS ||--o{ CONNECTIONS : "receives (as receiver)"
    USERS ||--o{ EVENTS : "creates"
    USERS ||--o{ EVENT_REGISTRATIONS : "registers"
    EVENTS ||--o{ EVENT_REGISTRATIONS : "has"
    USERS ||--o{ JOBS : "posts"
    JOBS ||--o{ JOB_APPLICATIONS : "receives"
    USERS ||--o{ JOB_APPLICATIONS : "submits (as student)"
    USERS ||--o{ ANNOUNCEMENTS : "posts"
    USERS ||--o{ MENTORSHIPS : "mentors"
    USERS ||--o{ MENTORSHIPS : "is mentored (as student)"
    MENTORSHIPS ||--o{ MENTORSHIP_QUESTIONS : "has"
    USERS ||--o{ DONATIONS : "donates"
    USERS ||--o{ NOTIFICATIONS : "receives"

    ROLES {
        bigint role_id PK
        varchar role_name
        varchar description
    }

    USERS {
        bigint user_id PK
        varchar first_name
        varchar last_name
        varchar email
        varchar password
        varchar phone_number
        varchar profile_picture_url
        bigint role_id FK
        boolean is_active
        boolean is_email_verified
        varchar verification_token
        varchar reset_token
        timestamp reset_token_expiry
        timestamp last_login
    }

    STUDENTS {
        bigint student_id PK
        bigint user_id FK
        varchar roll_number
        varchar department
        varchar course
        int current_year
        year expected_graduation_year
        decimal cgpa
        text skills
        text bio
        int profile_completion_pct
    }

    ALUMNI {
        bigint alumni_id PK
        bigint user_id FK
        varchar roll_number
        varchar department
        year graduation_year
        varchar current_company
        varchar job_title
        decimal years_of_experience
        text skills
        boolean is_mentor
        text mentor_bio
        boolean is_verified
    }

    CONNECTIONS {
        bigint connection_id PK
        bigint requester_id FK
        bigint receiver_id FK
        enum status
        varchar message
    }

    EVENTS {
        bigint event_id PK
        varchar title
        text description
        enum event_type
        varchar venue
        boolean is_online
        varchar meeting_link
        datetime start_datetime
        datetime end_datetime
        int max_attendees
        enum status
        bigint created_by FK
    }

    EVENT_REGISTRATIONS {
        bigint registration_id PK
        bigint event_id FK
        bigint user_id FK
        timestamp registration_date
        enum attendance_status
        timestamp checked_in_at
    }

    JOBS {
        bigint job_id PK
        varchar title
        varchar company_name
        enum job_type
        varchar location
        text description
        text requirements
        decimal min_experience
        varchar salary_range
        date application_deadline
        bigint posted_by FK
        enum status
    }

    JOB_APPLICATIONS {
        bigint application_id PK
        bigint job_id FK
        bigint student_id FK
        varchar resume_url
        text cover_letter
        enum status
    }

    ANNOUNCEMENTS {
        bigint announcement_id PK
        varchar title
        text content
        enum target_audience
        enum priority
        bigint posted_by FK
        boolean is_active
        timestamp expires_at
    }

    MENTORSHIPS {
        bigint mentorship_id PK
        bigint mentor_id FK
        bigint student_id FK
        varchar topic
        enum status
        text request_message
        timestamp started_at
        timestamp ended_at
    }

    MENTORSHIP_QUESTIONS {
        bigint question_id PK
        bigint mentorship_id FK
        text question_text
        text answer_text
        timestamp answered_at
    }

    DONATIONS {
        bigint donation_id PK
        bigint donor_id FK
        decimal amount
        varchar currency
        varchar purpose
        varchar payment_method
        varchar transaction_ref
        enum payment_status
        boolean is_anonymous
    }

    NOTIFICATIONS {
        bigint notification_id PK
        bigint user_id FK
        varchar title
        text message
        enum type
        varchar reference_type
        bigint reference_id
        boolean is_read
    }
```

## Notes on relationships

- **USERS is the hub.** Every other table relates back to `users`, since `students`/`alumni` are 1:1 extensions of a `users` row rather than separate identity tables — this avoids duplicating auth/contact fields and keeps a single source of truth for "who can log in."
- **CONNECTIONS has two FKs to the same table** (`requester_id`, `receiver_id`, both → `users.user_id`). The schema's `UNIQUE (requester_id, receiver_id)` constraint is **directional only** — the application layer (`ConnectionRepository.findBetweenUsers`) additionally checks both directions before creating a new request, since the database constraint alone would not catch a reverse-duplicate.
- **ON DELETE CASCADE** is used throughout for dependent rows (registrations, applications, questions, etc.), but the service layer also deletes dependent rows explicitly before deleting the parent in several places — see the cascade-delete notes in `StudentServiceImpl`, `AlumniServiceImpl`, `EventServiceImpl`, and `JobServiceImpl` for why correctness doesn't rely on the database constraint alone.

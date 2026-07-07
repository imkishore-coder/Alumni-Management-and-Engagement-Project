# Alumni Management System

A full-stack web application for managing relationships between a college/university and its students and alumni — covering authentication, profiles, events, job postings, mentorship, donations, networking, and admin reporting.

## Tech Stack

| Layer | Technology |
|---|---|
| Backend | Java 25, Spring Boot 3.3.4, Spring Security, Spring Data JPA / Hibernate |
| Database | MySQL 8.0+ |
| Auth | JWT (access + refresh tokens), BCrypt password hashing |
| PDF Reports | iText 7 Core |
| Build | Maven |
| Frontend | HTML5, CSS3 (custom design system), vanilla JavaScript, Bootstrap 5, Chart.js |

## Project Structure

```
alumni-management-system/
├── database/
│   └── schema.sql          # Full MySQL schema + seed data
├── backend/
│   ├── pom.xml
│   └── src/main/java/com/alumni/system/
│       ├── entity/          # JPA entities
│       ├── repository/      # Spring Data repositories
│       ├── service/         # Service interfaces + impl/
│       ├── controller/      # REST controllers
│       ├── dto/             # request/ and response/ DTOs
│       ├── security/        # JWT, UserPrincipal, filters
│       ├── config/          # SecurityConfig, WebConfig
│       ├── exception/       # Custom exceptions + global handler
│       └── enums/
├── frontend/
│   ├── css/design-system.css
│   ├── js/                  # api.js, ui.js, layout.js (shared)
│   └── pages/
│       ├── login.html, register.html, forgot-password.html, reset-password.html
│       ├── admin/           # 8 pages
│       ├── student/         # 7 pages
│       └── alumni/          # 8 pages
└── docs/
    ├── ER-diagram.md
    ├── sequence-diagram.md
    └── DEPLOYMENT.md
```

## User Roles

- **Admin** — manages students, alumni, events, jobs, announcements; views donation records and downloads PDF reports.
- **Student** — manages own profile, registers for events, applies to jobs, requests mentorship, browses the alumni directory, sends connection requests.
- **Alumni** — manages own profile, posts/manages job openings, offers mentorship, donates, registers for events, networks.

## Setup Instructions

### 1. Database

1. Install MySQL 8.0+ and ensure it's running.
2. Run the schema script:
   ```bash
   mysql -u root -p < database/schema.sql
   ```
3. **Generate real seed-user passwords.** The seed data ships with a placeholder (`BCRYPT_HASH_PLACEHOLDER`) instead of a hand-typed hash — a hash that wasn't actually produced by BCrypt can't be trusted to work, and a wrong one fails silently (every login just returns "invalid credentials"). After step 4 below (so the helper class is available), run:
   ```bash
   cd backend
   mvn compile exec:java -Dexec.mainClass="com.alumni.system.util.PasswordHashGenerator"
   ```
   This prints a real, self-verified hash for the password `Password@123`. Copy it, then run in MySQL:
   ```sql
   UPDATE users SET password = 'PASTE_HASH_HERE' WHERE password = 'BCRYPT_HASH_PLACEHOLDER';
   ```
   All seed accounts (see table below) now share that password.

### 2. Backend

1. Edit `backend/src/main/resources/application.properties`:
   - `spring.datasource.password` → your MySQL password
   - `app.jwt.secret` → a random string, **at least 32 characters** (HS256 requirement)
   - `spring.mail.*` → optional; if left as placeholders, email verification/reset links simply won't send, but registration/login/reset still work (see Known Limitations)
2. Build and run:
   ```bash
   cd backend
   mvn clean install
   mvn spring-boot:run
   ```
3. The API is served at `http://localhost:8080/api` (note the `/api` context path — every endpoint in this README and in the frontend's `js/api.js` already accounts for it).

### 3. Frontend

The frontend is static HTML/CSS/JS with no build step. It must be served as a proper web root (not opened via `file://`), because navigation throughout uses absolute paths like `/pages/admin/dashboard.html`.

```bash
cd frontend
python3 -m http.server 5500
```

Then visit `http://localhost:5500/pages/login.html`.

If you deploy the frontend under a subpath (e.g. `https://example.com/alumni/`) rather than a domain root, every absolute path reference will break — see `docs/DEPLOYMENT.md` for how to handle that case.

### 4. Default Login Credentials

After completing the password-hash step above, all seed accounts use **`Password@123`**:

| Role | Email |
|---|---|
| Admin | admin@alumnisystem.com |
| Student | rahul.sharma@student.edu |
| Student | priya.verma@student.edu |
| Alumni | sneha.iyer@alumni.edu |
| Alumni | vikram.singh@alumni.edu |

## Known Limitations

These are documented honestly rather than hidden:

- **No verified compilation.** This project was built in an environment without Maven Central / package-repository network access, so `mvn compile` was never actually run against this code by the author. Extensive manual cross-checking was done (every method call verified against its declaration, every DTO field checked against its consumer), but you should run `mvn clean compile` as your first step and report any error.
- **No real payment gateway.** The Donations feature records a donor-submitted transaction reference as `SUCCESS` immediately — there's no Stripe/Razorpay integration. See the Javadoc on `DonationServiceImpl` for how to extend this correctly if you add one (don't just flip the default status without adding a webhook verification path).
- **Email sending is optional and fails soft.** If `spring.mail.*` isn't configured, verification/reset emails simply don't send — registration, login, and password reset all still function; only the email notification itself is skipped.
- **Resume files are access-gated by login only, not by application ownership.** Anyone with a valid session and the direct URL can fetch an uploaded resume. A fully correct design would require a dedicated authenticated download endpoint scoped to the job poster/admin — flagged as a known follow-up, not implemented.
- **Frontend absolute paths require root-level static hosting.** See Setup Instructions step 3.

## API Documentation

There is no separate OpenAPI/Swagger doc. All endpoints are organized by controller under `backend/src/main/java/com/alumni/system/controller/`; each controller's `@RequestMapping` plus its methods' `@GetMapping`/`@PostMapping`/etc. annotations are the source of truth for paths and HTTP methods.

## Diagrams

See `docs/ER-diagram.md` and `docs/sequence-diagram.md`.

## Deployment

See `docs/DEPLOYMENT.md`.

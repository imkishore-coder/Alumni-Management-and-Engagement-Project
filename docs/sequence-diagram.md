# Sequence Diagrams

Both diagrams below trace the exact logic in `AuthServiceImpl.login()` and `EventServiceImpl.registerForEvent()` — including the real order of checks — rather than a simplified or idealized version of the flow.

## 1. Login & JWT Issuance

```mermaid
sequenceDiagram
    actor User
    participant FE as Frontend (api.js)
    participant AC as AuthController
    participant AS as AuthServiceImpl
    participant UR as UserRepository
    participant PE as PasswordEncoder
    participant JU as JwtUtil
    participant DB as MySQL

    User->>FE: Enter email + password, submit
    FE->>AC: POST /api/auth/login {email, password}
    AC->>AS: login(request)
    AS->>UR: findByEmailIgnoreCase(email)
    UR->>DB: SELECT * FROM users WHERE email = ?
    DB-->>UR: User row (or none)
    alt no user found
        AS-->>AC: throw AuthenticationFailedException
        AC-->>FE: 401 "Invalid email or password"
        FE-->>User: Show error toast
    end
    AS->>PE: matches(rawPassword, user.password)
    alt password does not match
        AS-->>AC: throw AuthenticationFailedException
        AC-->>FE: 401 "Invalid email or password"
        FE-->>User: Show error toast
    end
    AS->>AS: check user.isActive
    alt account deactivated
        AS-->>AC: throw AuthenticationFailedException
        AC-->>FE: 401 "Account deactivated"
        FE-->>User: Show error toast
    end
    AS->>UR: save(user) — updates last_login
    UR->>DB: UPDATE users SET last_login = NOW()
    AS->>JU: generateAccessToken(principal)
    JU-->>AS: short-lived JWT (24h, per app.jwt.expiration-ms)
    AS->>JU: generateRefreshToken(principal)
    JU-->>AS: long-lived JWT (7d, per app.jwt.refresh-expiration-ms)
    AS-->>AC: AuthResponse {accessToken, refreshToken, user}
    AC-->>FE: 200 OK + AuthResponse
    FE->>FE: Auth.setSession() — stores tokens in localStorage
    FE-->>User: Redirect to role-specific dashboard
```

**Token refresh** (happens silently, not user-initiated): every subsequent request attaches `Authorization: Bearer <accessToken>` via `JwtAuthenticationFilter`. If a request returns 401 and a refresh token exists, `api.js`'s `apiRequest()` calls `POST /auth/refresh-token` exactly once and retries the original request — only redirecting to login if that retry also fails.

## 2. Event Registration

```mermaid
sequenceDiagram
    actor Student
    participant FE as Frontend
    participant EC as EventController
    participant ES as EventServiceImpl
    participant ER as EventRepository
    participant RR as EventRegistrationRepository
    participant DB as MySQL

    Student->>FE: Click "Register" on an event card
    FE->>EC: POST /api/events/{eventId}/register (JWT in header)
    EC->>ES: registerForEvent(eventId, userId)
    ES->>ER: findById(eventId)
    ER->>DB: SELECT * FROM events WHERE event_id = ?
    alt event not found
        ES-->>EC: throw ResourceNotFoundException
        EC-->>FE: 404
    end
    ES->>RR: existsByEvent_EventIdAndUser_UserId(eventId, userId)
    RR->>DB: SELECT 1 FROM event_registrations WHERE ...
    alt already registered
        ES-->>EC: throw DuplicateResourceException
        EC-->>FE: 409 "You are already registered"
        FE-->>Student: Show error toast
    end
    ES->>ES: check event.status not CANCELLED/COMPLETED
    alt registration closed
        ES-->>EC: throw IllegalArgumentException
        EC-->>FE: 400 "Registration is closed"
    end
    opt event.maxAttendees is set
        ES->>RR: countByEvent_EventId(eventId)
        RR->>DB: SELECT COUNT(*) FROM event_registrations WHERE event_id = ?
        alt count >= maxAttendees
            ES-->>EC: throw IllegalArgumentException
            EC-->>FE: 400 "Event has reached capacity"
        end
    end
    ES->>RR: save(new EventRegistration)
    RR->>DB: INSERT INTO event_registrations (...)
    ES-->>EC: EventRegistrationResponse
    EC-->>FE: 201 Created
    FE-->>Student: Show success toast, refresh event list
```

Note the check ordering matters: duplicate-registration is checked **before** the closed-status check, and the closed-status check **before** the capacity check — matching the literal order in `EventServiceImpl.registerForEvent()`, not an arbitrary choice. A student re-clicking "Register" on an event they already joined gets the duplicate message, not a capacity message, even if the event happens to also be full.

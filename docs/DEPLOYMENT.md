# Deployment Guide

## Before you deploy anywhere

Run `mvn clean compile` (then `mvn clean package`) locally first. This project was built in a sandboxed environment with no access to Maven Central or any package repository, so the backend code has been extensively manually cross-checked but **never actually compiled**. Don't skip straight to a server — catch any compile error locally first, where iteration is fast.

## Backend Deployment

### Option A — Plain JAR on a VM

1. `cd backend && mvn clean package` → produces `target/alumni-management-system.jar`
2. Copy the jar and a production `application.properties` to the server.
3. Set real values for: `spring.datasource.*`, `app.jwt.secret` (32+ random characters — never reuse the placeholder), `spring.mail.*` if you want email features, `app.cors.allowed-origins` (must include your actual frontend's origin), `app.frontend.base-url` (used to build links inside verification/reset emails).
4. Run with an external config file rather than baking secrets into the jar:
   ```bash
   java -jar alumni-management-system.jar --spring.config.location=file:/etc/alumni-system/application.properties
   ```
5. Put a process manager in front of it (systemd unit, or a Docker container with a restart policy) so it survives reboots/crashes.

### Option B — Containerized

A minimal `Dockerfile` (not included by default — add one if you want this path):
```dockerfile
FROM eclipse-temurin:25-jre
COPY target/alumni-management-system.jar app.jar
ENTRYPOINT ["java", "-jar", "/app.jar"]
```
Pass configuration via environment variables using Spring's relaxed binding (e.g. `SPRING_DATASOURCE_PASSWORD`, `APP_JWT_SECRET`) rather than baking a properties file into the image.

### Database

- Run `database/schema.sql` against your production MySQL instance.
- Complete the password-hash step from the main README **before** going live — don't ship the `BCRYPT_HASH_PLACEHOLDER` seed rows to production at all; either delete the seed `INSERT` statements or replace them with real accounts you create through the registration flow.
- Take the `ON DELETE CASCADE` constraints into account before granting any direct DB access to non-admin staff — several deletes cascade by design (see the ER diagram notes).

### File uploads

`app.upload.dir=uploads` is a relative path by default, meaning uploaded files live wherever the JVM's working directory happens to be. For production:
- Set `app.upload.dir` to an absolute path on persistent storage (not a container's ephemeral filesystem, or uploads vanish on redeploy).
- Make sure that path survives deployments/restarts — back it up like you would the database.

## Frontend Deployment

The frontend is static files with **no build step** — but it uses **absolute paths** everywhere (`/pages/admin/dashboard.html`, `/css/design-system.css`, `/js/api.js`), which only resolve correctly if the `frontend/` folder's contents are served as your site's **root**.

### If your frontend lives at the domain root (e.g. `https://alumni.example.com/`)

No changes needed. Point any static host (Nginx, Apache, Netlify, S3+CloudFront, GitHub Pages on a custom domain, etc.) at the `frontend/` directory and it works as-is.

Example Nginx config:
```nginx
server {
    listen 80;
    server_name alumni.example.com;
    root /var/www/alumni-frontend;
    index pages/login.html;

    location / {
        try_files $uri $uri/ =404;
    }
}
```

### If your frontend lives under a subpath (e.g. `https://example.com/alumni-app/`)

Every absolute path will break, because the browser resolves `/pages/login.html` against the domain root, not your subpath. You have two real options:

1. **Don't use a subpath.** Deploy to a subdomain instead (`alumni.example.com`) — by far the simplest fix, since it requires no code changes.
2. **Rewrite every absolute path to be relative or subpath-aware**, which means editing `js/api.js`'s `Auth.guard()`/`roleHomePage()` redirects, `js/layout.js`'s `NAV_CONFIG` hrefs, and every `href="/pages/..."` across all 27+ HTML pages. This is mechanical but not small — budget real time for it, and grep for `href="/` and `window.location.href = '/` to find every instance.

### Connecting the frontend to a non-localhost backend

Edit `API_BASE_URL` in `frontend/js/api.js`:
```js
const API_BASE_URL = 'https://your-backend-domain.com/api';
```
This is the **only** place the backend URL is configured — there's no environment-variable system for the static frontend, since it has no build step.

### CORS

Whatever origin you deploy the frontend to, add it to the backend's `app.cors.allowed-origins` (comma-separated). A mismatch here manifests as requests silently failing in the browser console with a CORS error, not a clear API error message — check this first if the frontend can't reach the backend after deployment.

## Post-Deployment Checklist

- [ ] `mvn clean compile` passed locally before deploying
- [ ] Seed `BCRYPT_HASH_PLACEHOLDER` rows removed or replaced with real hashed credentials
- [ ] `app.jwt.secret` is a real random value, not the placeholder
- [ ] `app.cors.allowed-origins` includes the actual deployed frontend origin
- [ ] `app.upload.dir` points to persistent, backed-up storage
- [ ] `API_BASE_URL` in `js/api.js` points to the real backend URL
- [ ] Frontend is served from a domain/subdomain root, or all absolute paths have been rewritten
- [ ] A real registration → login → core-feature smoke test has been run end-to-end

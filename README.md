# Mingled

Mingled is an Angular dating discovery app with Spring Boot microservices. The backend now has a dedicated auth service plus profile and discovery services. Authentication accounts and refresh sessions are stored in PostgreSQL; the starter profile catalog and discovery likes remain in memory.

## Requirements

- Node.js 24 or newer
- Java 21
- Maven 3.9 or newer
- Docker Compose (for PostgreSQL)

## Local setup

Start PostgreSQL from the backend folder:

```powershell
cd backend
Copy-Item .env.example .env
# Edit .env and set a private random MINGLED_JWT_SECRET_BASE64 (at least 32 random bytes, base64 encoded).
docker compose up -d postgres
```

Set the same JWT secret in the shell used to launch all three services. Create it with `openssl rand -base64 32` or an equivalent cryptographically secure generator. Do not use the placeholder from `.env.example` outside local setup.

```powershell
$env:MINGLED_JWT_SECRET_BASE64 = '<your-generated-base64-secret>'
$env:DATABASE_PASSWORD = 'mingled_dev' # must match docker-compose.yml unless overridden there
cd backend
mvn -pl auth-service spring-boot:run
```

In two more terminals, set `MINGLED_JWT_SECRET_BASE64` to the same value and run:

```powershell
cd backend
mvn -pl profile-service spring-boot:run
```

```powershell
cd backend
$env:PROFILE_SERVICE_URL = 'http://localhost:8081'
mvn -pl discovery-service spring-boot:run
```

Run the Angular app in another terminal:

```powershell
cd frontend
npm install
npm start
```

Open `http://localhost:4200`.

## Services

| Service | Port | Endpoints |
| --- | ---: | --- |
| Auth service | 8080 | `POST /api/auth/signup`, `/signin`, `/refresh`, `/signout` |
| Profile service | 8081 | `GET /api/profiles`, `GET /api/profiles/{id}` |
| Discovery service | 8082 | `POST /api/likes/{profileId}`, `GET /api/matches` |

The profile and discovery APIs require `Authorization: Bearer <accessToken>`. Discovery forwards the authenticated bearer token when validating a profile. Auth responses include a 15-minute signed access token. The 30-day refresh token is sent only as an HttpOnly, SameSite=Strict cookie; refresh sessions are stored as SHA-256 hashes and rotated on refresh, and signout revokes the session. The Angular app keeps the short-lived access token in memory and refreshes it automatically after a 401. Passwords use BCrypt, signup requires at least 12 characters, and five failed sign-in attempts cause a 15-minute account lock. Signup expects `email`, `password`, and `displayName`; signin expects `email` and `password`; refresh and signout use the HttpOnly cookie.

## Current scope and production work

This is a secure local-development baseline, not a complete production identity platform. The Angular app now includes sign-up/sign-in, a root-level signed-in gate, field validation, account-lockout feedback, bearer-token attachment, automatic token refresh, and sign-out. It keeps access tokens in memory and stores only the display account in tab-scoped session storage. The auth cookie is HttpOnly and SameSite=Strict; set `MINGLED_COOKIE_SECURE=true` behind HTTPS. Profile catalog entries and likes are still in-memory demo data and reset when those services restart. Before production, add the desired account verification and password recovery delivery (email provider), MFA policy, distributed rate limiting, secrets management, database migrations/backups, durable profile/like storage, and an API gateway or equivalent edge controls. Use HTTPS and unique generated signing secrets in each deployed environment. The PostgreSQL compose password is for local development only.



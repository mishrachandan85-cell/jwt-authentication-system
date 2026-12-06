# In-Memory JWT User Authentication + Product API

Full-stack machine-test starter: Java 17, Spring Boot 3, Spring Security, JWT (JJWT), BCrypt, PostgreSQL, Swagger/OpenAPI, and an Express.js static frontend/proxy.

## Architecture and storage
- Users are held in a thread-safe in-memory `ConcurrentHashMap`. Passwords are BCrypt hashes, never plaintext. **All users disappear when the backend restarts.**
- Products are persisted in PostgreSQL using Spring Data JPA.
- JWT is stateless; logout stores revoked token strings in an in-memory denylist until token expiry. Restarting the backend clears that denylist, so use a persistent denylist (Redis/database) in production.
- Express serves the browser UI on port 3000 and proxies `/api` to Spring Boot on port 8080.

## Prerequisites
- JDK 17+, Maven 3.9+, Node.js 18+, npm, Docker Desktop (or a local PostgreSQL 16 instance).

## Run
1. Start PostgreSQL from the project root:
   ```bash
   docker compose up -d
   ```
2. Start backend:
   ```bash
   cd backend
   mvn spring-boot:run
   ```
3. In another terminal start frontend:
   ```bash
   cd frontend
   npm install
   npm start
   ```
4. Open http://localhost:3000. Swagger UI: http://localhost:8080/swagger-ui/index.html

Default local database is `jwtdb`, username `postgres`, password `postgres`. Override with `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`. Set a unique Base64 JWT secret via `JWT_SECRET` (at least 32 decoded bytes) and `JWT_EXPIRATION_MS` before deployment.

## User sign-up rules
- Username: 8–50 characters.
- Email: valid email format and must contain both `@` and `_` (e.g. `alex_smith@example.com`).
- Password: 8–12 characters, with uppercase, lowercase, digit, and special character.
- User type: exactly `Standard User` or `Administrator`.
- BCrypt strength 12.
- Country check uses client IP and ip-api.com for public IPs; configured blocked ISO country codes default to `SY,AF,IR,KP`. Local/private IPs are treated as India (`IN`) for local development when `app.geo.allow-private-addresses=true`. Configure a trusted proxy carefully; never trust arbitrary `X-Forwarded-For` from the public internet. The free ip-api endpoint is an external dependency and should be replaced with a reliable GeoIP provider for production.

**Security note:** The assignment explicitly asks for the user to submit a user type, so this demo accepts `Administrator` during public registration. In a real application, never allow self-assignment of administrator privileges: create admins through a protected operator workflow or seed process.

## API endpoints
All protected endpoints require `Authorization: Bearer <JWT>`.

| Method | Endpoint | Access | Purpose |
|---|---|---|---|
| POST | `/api/auth/register` | Public | Register an in-memory user |
| POST | `/api/auth/login` | Public | Login; returns JWT |
| POST | `/api/auth/logout` | Bearer token | Revoke current JWT |
| GET | `/api/auth/error` | Public | Returns `Login Failed` with 401 |
| POST | `/api/auth/otp/request` | Public | Generate 6-digit OTP (printed to backend console for demo) |
| POST | `/api/auth/otp/verify` | Public | Verify OTP (5-minute expiry, one-time use) |
| GET | `/api/dashboard` | Authenticated | Returns `Welcome <Username>` |
| GET | `/api/settings` | Administrator | Role-protected settings endpoint |
| POST | `/api/products` | Authenticated | Create product |
| GET | `/api/products` | Authenticated | List, paginate, sort, filter by name |
| GET | `/api/products/{id}` | Authenticated | Read product |
| PUT | `/api/products/{id}` | Authenticated | Update product |
| DELETE | `/api/products/{id}` | Authenticated | Delete product |

OTP is provided as a separate demo workflow because the machine-test sign-up fields do not specify an OTP field or delivery provider. The generated OTP is logged to the backend console; integrate an email/SMS provider and persist verification state if OTP must be mandatory before registration.

## Example requests (Postman)

### Register
`POST http://localhost:8080/api/auth/register`
```json
{
  "username": "alexmishra",
  "email": "alex_mishra@example.com",
  "password": "Strong@123",
  "userType": "Standard User"
}
```

### Login
`POST http://localhost:8080/api/auth/login`
```json
{ "username": "alexmishra", "password": "Strong@123" }
```
Copy the returned `token` and set `Authorization` → `Bearer Token` in Postman.

### Dashboard
`GET http://localhost:8080/api/dashboard`
Expected: `{"message":"Welcome alexmishra"}`

### Settings
`GET http://localhost:8080/api/settings` — Standard User gets HTTP 403; Administrator gets HTTP 200.

### Logout
`POST http://localhost:8080/api/auth/logout` with the same Bearer token. Expected: `{"message":"alexmishra Logged Out"}`. Reusing the token on dashboard returns HTTP 401.

### Create product
`POST http://localhost:8080/api/products`
```json
{ "name": "Laptop", "description": "Business laptop", "price": 799.99 }
```

### List products
`GET http://localhost:8080/api/products?page=0&size=10&sort=name&direction=asc&search=lap`

## Postman test sequence
1. Register Standard User and Administrator (use distinct usernames/emails).
2. Login as Standard User; save token; call dashboard (200), settings (403), products (200/CRUD).
3. Logout; call dashboard with old token (401).
4. Login as Administrator; call settings (200).
5. Try invalid username/email/password/userType and confirm HTTP 400 validation response.
6. Try blocked country using a test GeoIP provider/stub or a request originating from a blocked country.

## Notes / production hardening
- `ddl-auto: update` is convenient for the assignment; use Flyway/Liquibase migrations in production.
- Add rate limiting, account lockout, email verification, refresh-token rotation, audit logging, HTTPS, secret management, and integration tests.
- The OTP endpoint logs secrets only for local demonstration. Never log OTPs in production.
- The denylist and user store are intentionally in-memory to match the title; use Redis/database if persistence across restarts is required.
- Product fields are validated and database access uses parameterized JPA queries.

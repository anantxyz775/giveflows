# GiveFlow Backend (Java / Spring Boot)

Backend for the GiveFlow charity donation platform — verified NGOs, login-gated
donations, auto-generated 80G tax receipts, and a public donor leaderboard.

## Stack

- Java 17+
- Spring Boot 3.3.2 (Web, Security, Data JPA, Validation, DevTools)
- PostgreSQL (prod) / H2 in-memory (dev)
- Flyway (schema migrations for prod)
- JWT auth via `jjwt`
- OpenPDF (`com.github.librepdf:openpdf`) for generating receipt PDFs
- Lombok
- Maven

## Domain model

- **User** — an account. Login is required to donate (this was a deliberate choice —
  guest checkout was intentionally dropped in favor of authenticated donations).
- **Ngo** — a verified charity in the catalog. Admin/seed-managed (`DataSeeder`
  populates four NGOs on first startup), not created by end users. Uses a plain
  `Long` id (not UUID) because the existing frontend embeds the id directly,
  unquoted, inside inline `onclick="openModal(${ngo.id}, ...)"` JS.
- **Donation** — a donor's gift to an NGO. Stores a snapshot `donorName`/`donorEmail`
  (defaults to the account's, but can be overridden per-donation), an optional PAN,
  and a unique `receiptNo` used both as the display reference and the lookup key
  for the receipt PDF.

## Project structure

```
src/main/java/com/giveflow/
├── GiveFlowApplication.java
├── config/
│   ├── SecurityConfig.java          # JWT filter chain, CORS, public vs. authenticated routes
│   ├── JpaConfig.java               # enables createdAt/updatedAt auditing
│   └── DataSeeder.java              # seeds the NGO catalog on first startup
├── security/
│   ├── JwtUtil.java
│   ├── JwtAuthenticationFilter.java
│   └── JwtAuthenticationEntryPoint.java   # consistent {"success":false,"error":...} on 401
├── controller/
│   ├── AuthController.java          # /api/auth/register, /login
│   ├── UserController.java          # /api/users/me, /api/users/{id}
│   ├── NgoController.java           # /api/ngos (public read + search)
│   ├── DonationController.java      # /api/donate, /api/receipts/{receiptNo}/download
│   └── LeaderboardController.java   # /api/leaderboard/donors (public)
├── service/
│   ├── AuthService.java
│   ├── UserService.java
│   ├── NgoService.java
│   ├── DonationService.java         # creates donations, bumps NGO raisedAmount, leaderboard query
│   └── ReceiptService.java          # renders the 80G receipt PDF on demand
├── repository/
│   ├── UserRepository.java
│   ├── NgoRepository.java
│   └── DonationRepository.java      # includes the leaderboard aggregation query
├── entity/
│   ├── BaseEntity.java, User.java, Role.java
│   ├── Ngo.java                     # Long id — see note above
│   └── Donation.java
├── dto/
│   ├── request/  — RegisterRequest, LoginRequest, DonateRequest
│   └── response/ — AuthResponse, UserResponse, NgoResponse, DonateResponse,
│                   ReceiptInfo, DonorLeaderboardResponse, ApiResponse<T>
└── exception/
    └── GlobalExceptionHandler.java  # maps every exception to {"success":false,"error":"..."}

src/main/resources/
├── application.yml                  # dev (H2) + prod (Postgres) profiles
└── db/migration/V1__init_schema.sql # Flyway schema for Postgres (users, ngos, donations)
```

## Why the response shape is what it is

The frontend was already written against a specific JSON contract, so the backend
was built to match it exactly rather than the other way round:

- List/read endpoints (`/api/ngos`, `/api/leaderboard/donors`) return
  `{"success": true, "data": [...]}` via the generic `ApiResponse<T>` wrapper.
- `/api/donate` returns `{"success": true, "receipt": {"receiptNo": "...", "receiptUrl": "..."}}`.
- Every error — validation, 404, 401, 403, 409, or an unexpected 500 — comes back as
  `{"success": false, "error": "human-readable message"}`, so the frontend's
  `if (json.success) ... else alert(json.error)` pattern works everywhere without
  special-casing individual endpoints.
- The leaderboard DTO uses `@JsonProperty("donation_count")` / `@JsonProperty("total_amount")`
  to produce snake_case keys on the wire, matching the frontend's `d.donation_count` /
  `d.total_amount` accessors without requiring any frontend changes.

## 1. Run locally with H2 (fastest — no DB install needed)

```bash
cd giveflow
mvn spring-boot:run
```

The `dev` profile (active by default) uses an in-memory H2 database, auto-creates
the schema, seeds the NGO catalog, and exposes a browser console at
`http://localhost:8080/h2-console` (JDBC URL: `jdbc:h2:mem:giveflow`, user `sa`, no password).

## 2. Run with PostgreSQL (prod profile)

```bash
createdb giveflow

export DB_HOST=localhost
export DB_PORT=5432
export DB_NAME=giveflow
export DB_USERNAME=giveflow_user
export DB_PASSWORD=changeme
export JWT_SECRET=$(openssl rand -base64 32)

mvn spring-boot:run -Dspring-boot.run.profiles=prod
```

Flyway runs `V1__init_schema.sql` automatically; `DataSeeder` then populates the
NGO catalog on first boot, same as in dev.

## 3. Build a runnable jar

```bash
mvn clean package
java -jar target/giveflow-backend-1.0.0.jar --spring.profiles.active=prod
```

## 4. Run tests

```bash
mvn test
```

## 5. Try the API (curl)

**Register / Login**
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"fullName":"Aarav Sharma","email":"aarav@example.com","password":"password123"}'
```
Save the returned `token`.

**Browse NGOs (public, no token needed)**
```bash
curl "http://localhost:8080/api/ngos?search=child"
```

**Donate (requires the token)**
```bash
curl -X POST http://localhost:8080/api/donate \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <TOKEN>" \
  -d '{"ngoId":1,"amount":1000,"panNumber":"ABCDE1234F","paymentMethod":"UPI"}'
```
Returns `{"success":true,"receipt":{"receiptNo":"GF-...","receiptUrl":"/api/receipts/GF-.../download"}}`.

**Download the receipt PDF**
```bash
curl -H "Authorization: Bearer <TOKEN>" \
  http://localhost:8080/api/receipts/GF-XXXXXXXX-XXXXXX/download -o receipt.pdf
```

**Leaderboard (public)**
```bash
curl http://localhost:8080/api/leaderboard/donors
```

## Endpoint summary

| Method | Path | Auth | Description |
|---|---|---|---|
| POST | `/api/auth/register` | none | Create account, returns JWT |
| POST | `/api/auth/login` | none | Authenticate, returns JWT |
| GET | `/api/users/me` | required | Current user profile |
| GET | `/api/users/{id}` | required | Get user by id |
| GET | `/api/ngos?search=...` | none | Browse/search NGOs |
| GET | `/api/ngos/{id}` | none | Get one NGO |
| POST | `/api/donate` | required | Donate to an NGO, get a receipt reference |
| GET | `/api/receipts/{receiptNo}/download` | required (donor only) | Download the 80G PDF receipt |
| GET | `/api/leaderboard/donors` | none | Top donors, aggregated |

## Notes & next steps

- **Login is required to donate.** The receipt download endpoint also requires a
  token and checks that the requester is the donor who made it — a plain
  `window.open()` can't attach an `Authorization` header, so the frontend fetches
  the PDF as a blob and opens that instead (see the frontend section below).
- **CORS** is wide open (`*`) for dev convenience — lock `allowedOriginPatterns`
  down to your real frontend origin(s) in `SecurityConfig` before deploying.
- **JWT secret**: set `JWT_SECRET` via environment variable in any real deployment
  — the default in `application.yml` is dev-only.
- NGOs are seeded, not user-created. If you want an admin UI to manage them later,
  add an `ADMIN`-gated CRUD controller over `NgoRepository`.
- Consider adding: refresh tokens, rate limiting on `/api/auth/**` and `/api/donate`,
  and a real payment gateway integration (the current `paymentMethod` field is just
  a label — no actual payment processing happens here).

# Film Festival Submission Portal (Lab 02)

## Setup
Requires Java 17+. From the project folder:

    .\mvnw.cmd spring-boot:run      # Windows
    ./mvnw spring-boot:run          # macOS / Linux

The API runs on http://localhost:8080.

## Database
File-based H2 stored in `./data/`, so records survive restarts. Hibernate creates the tables.
Delete `./data/` to reset.

## Endpoints

| Method | Profiles | Listings |
|---|---|---|
| POST, GET | /api/profiles | /api/listings |
| GET, PUT, PATCH | /api/profiles/{id} | /api/listings/{id} |
| GET | /api/profiles/search?tag=documentary | /api/listings/search?tag=short-film |
| GET | | /api/listings/by-owner/{ownerId} |

Create a profile:

    {"name":"Mira Sen","email":"mira@example.test","bio":"Independent documentary filmmaker","tags":["documentary"]}

Create a listing:

    {"title":"Night Market","synopsis":"Short documentary about an evening market","tags":["short-film"],"filmmakerId":1}

## DTO decisions
- Separate create, replace, patch and response DTOs. Entities never leave the service layer.
- PUT requires every editable field.
- PATCH changes only supplied fields. Omitted and explicit `null` both keep the current value. `"tags": []` clears tags.
- Emails are stored in lowercase and are unique.
- A listing returns `filmmakerId` instead of the nested profile.

## Verification
With the app running:

    powershell -ExecutionPolicy Bypass -File .\verify.ps1

Results are saved to `verification.txt`.

Restart check: stop the app, start it again, and confirm `GET /api/listings` still returns the records.

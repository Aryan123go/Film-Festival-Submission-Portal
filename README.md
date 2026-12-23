# Film Festival Submission Portal (Lab 03)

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
- PATCH changes only supplied fields. Explicit `null` is rejected with 400. `{}` changes nothing. `"tags": []` clears tags.
- Emails are stored in lowercase and are unique.
- A listing returns `filmmakerId` instead of the nested profile.

## Validation and errors
Names and titles: 2 to 100 characters. Bio and synopsis: 5 to 1000. Tags: at most 10, each 1 to 40. Text is trimmed first.
Errors return `status`, `message`, `path` and `errors`.

## Pagination
All collection routes accept `page` (default 0) and `size` (default 10, 1 to 100), sorted by ID.
They return `content`, `page`, `size`, `totalElements`, `totalPages`, `first` and `last`.

## Verification
Automated test (includes the 500 response):

    .\mvnw.cmd test

With the app running:

    powershell -ExecutionPolicy Bypass -File .\verify.ps1

Results are saved to `verification.txt`.

Restart check: stop the app, start it again, and confirm `GET /api/listings` still returns the records.

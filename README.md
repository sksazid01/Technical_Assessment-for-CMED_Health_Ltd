# Prescription Management System (Spring Boot)

Secure, minimal prescription management app with authentication, validation, reporting, and REST API.

## Quick Start

Requirements: Java 17+

```bash
# Clone
git clone https://github.com/sksazid01/Technical_Assessment-for-CMED_Health_Ltd.git
cd CMED_intern_Task

# Development (H2 in-memory, H2 console enabled)
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev

# Production (file-based H2)
./mvnw clean package
java -Dspring.profiles.active=prod -jar target/prescription-system-1.0.0.jar
```

URLs:
- App: http://localhost:8080
- Swagger: http://localhost:8080/swagger-ui.html
- H2 console (dev): http://localhost:8080/h2-console

Demo credentials:
- admin / admin123 (ADMIN)
- doctor / doctor123 (USER)

## Features

- Authentication (BCrypt) and CSRF protection
- Prescription CRUD with server- and client-side validation
- Date-range filtering (default: current month)
- Day-wise report: prescription count per day
- REST API + Swagger docs
- External API consumption (RxNav) with graceful fallback

## API (selected)

- GET `/api/v1/prescription?startDate=YYYY-MM-DD&endDate=YYYY-MM-DD`
- GET `/api/v1/prescription/{id}`
- GET `/api/v1/drug-interaction`

Web:
- `/login`, `/prescriptions`, `/prescriptions/new`, `/prescriptions/edit/{id}`
- `/prescriptions/report`, `/prescriptions/drug-interaction`

## Configuration

Profiles:
- `application.yml` – common settings
- `application-dev.yml` – dev: in-memory H2, H2 console enabled, `ddl-auto=create-drop`
- `application-prod.yml` – prod: file-based H2, `ddl-auto=update`, H2 console disabled

## Notes

- Swagger UI is public by default; restrict access at the edge in production if needed.
- Postman files: see `POSTMAN_GUIDE.md` and the collection/env JSONs in the repo.

---
CMED Health Ltd — Connecting People, Saving Lives

# TraceGuard – API Failure Detection and Recovery Platform

A full-stack API monitoring starter application built with React, Java 17, Spring Boot, REST APIs and MySQL.

## Features
- Register and delete monitored public HTTP/HTTPS GET endpoints
- Manually run health checks
- Automatically check active endpoints every 60 seconds
- Record HTTP status, response duration, result and timestamp
- Dashboard counts for operational, failing and unknown endpoints
- Recent monitoring activity and response-time chart
- Basic URL validation intended to reduce SSRF risk

## Requirements
- Java 17+
- Node.js 20+ (Node 22 LTS recommended)
- MySQL 8+
- Git (optional)

## 1. Create the database
Run in MySQL Workbench:
```sql
CREATE DATABASE traceguard_db;
```

## 2. Configure backend database credentials
Open `traceguard-backend/src/main/resources/application.properties`.
Set `spring.datasource.username` and `spring.datasource.password`, or set environment variables:
- `DB_USERNAME`
- `DB_PASSWORD`
- Optional `DB_URL`

The default username is `root` and default password is blank. Change this to match your local MySQL setup.

## 3. Run Spring Boot (Windows)
Open a terminal in `traceguard-backend`:
```powershell
.\mvnw.cmd spring-boot:run
```
Linux/macOS:
```bash
./mvnw spring-boot:run
```
Backend: http://localhost:8080
Health: http://localhost:8080/actuator/health

If the wrapper scripts are missing, generate/download a Maven wrapper using a Maven installation or re-generate the project from Spring Initializr.

## 4. Run React
Open a second terminal in `traceguard-frontend`:
```bash
npm install
npm run dev
```
Frontend: http://localhost:5173

## 5. Try a public test endpoint
In the dashboard choose Add endpoint:
- Name: JSONPlaceholder Posts
- URL: https://jsonplaceholder.typicode.com/posts/1

Then click Check. The endpoint must be reachable from the computer running Spring Boot.

## REST API endpoints
| Method | Endpoint | Purpose |
|---|---|---|
| GET | `/api/apis` | List registered APIs |
| POST | `/api/apis` | Register an API |
| PUT | `/api/apis/{id}` | Update API details |
| DELETE | `/api/apis/{id}` | Delete API and its history (database FK may require cascade configuration if history exists) |
| POST | `/api/apis/{id}/check` | Run a manual check |
| GET | `/api/apis/{id}/history` | Latest 50 checks for one API |
| GET | `/api/checks/recent` | Latest 100 checks |
| GET | `/api/dashboard` | Dashboard statistics |

Example create request:
```json
{
  "name": "JSONPlaceholder Posts",
  "url": "https://jsonplaceholder.typicode.com/posts/1",
  "method": "GET"
}
```

## Important limitations and security notes
- This is a local-development starter, not a production-ready monitoring service.
- Only GET checks are implemented in this version.
- Scheduled checks run once per minute; tune this interval and add concurrency/rate limits before monitoring many endpoints.
- URL validation blocks common local/private destinations, but DNS rebinding and other SSRF edge cases require a hardened outbound network policy or egress proxy in production.
- Do not monitor services without authorization. Do not add secrets or sensitive URLs.
- The current dashboard is a local single-user interface. Authentication, authorization, multi-tenancy, notification delivery, robust retries, TLS policy, and production deployment are future enhancements.
- Response time chart uses the latest fetched check records and is a starter visualization, not a full historical analytics system.

## Suggested next improvements
1. Add authentication and role-based access.
2. Add timeout configuration and retry/backoff.
3. Add response schema fingerprinting and JSON diff.
4. Add alert rules and email notifications.
5. Add pagination, filtering and export.
6. Add automated tests and Docker deployment.

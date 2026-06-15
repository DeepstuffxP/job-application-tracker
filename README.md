# Job Application Tracker API

A Spring Boot REST API to track job applications — where you applied, what stage you're at, and a full history of every status change.

Built this because keeping track of applications in a spreadsheet gets messy fast.

## What it does

- Add job applications with company, position and notes
- Update status as you progress (APPLIED → INTERVIEW → OFFER → REJECTED)
- Every status change is logged automatically so you can see the full timeline
- Applications stuck at APPLIED for 30+ days get marked EXPIRED automatically every night
- All data is paginated so fetching 100+ applications doesn't kill performance

## Tech

- Java 21, Spring Boot 4.1.0, PostgreSQL
- Spring Security + JWT for auth
- Spring Data JPA + Hibernate
- Lombok, Maven

## How to run

1. Clone the repo
```bash
git clone https://github.com/DeepstuffxP/job-tracker.git
cd job-tracker
```

2. Create a PostgreSQL database
```sql
CREATE DATABASE jobtracker_db;
```

3. Update `src/main/resources/application.properties`:
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/jobtracker_db
spring.datasource.username=your_username
spring.datasource.password=your_password
```

4. Run it
```bash
./mvnw spring-boot:run
```

API runs on `http://localhost:8080`

## Endpoints

### Auth
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/auth/register` | Create account |
| POST | `/api/auth/login` | Login and get JWT token |

### Applications (requires Authorization: Bearer token)
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/applications` | Add new application |
| GET | `/api/applications?page=0&size=10` | Get your applications (paginated) |
| GET | `/api/applications/filter?status=INTERVIEW` | Filter by status |
| PUT | `/api/applications/{id}/status` | Update status |
| DELETE | `/api/applications/{id}` | Delete application |
| GET | `/api/applications/{id}/history` | View full status history |

## Frontend

Includes a basic HTML/CSS/JS frontend served by Spring Boot.

To access it:
1. Run the Spring Boot app
2. Open `http://localhost:8080` in your browser
3. Register an account, login and start tracking applications

## Database structure

Three tables — `users`, `job_applications`, `status_history`. Every application belongs to one user. Every status change creates a new history record.

## The scheduling bit

A cron job runs at midnight every day:
- Finds all APPLIED applications older than 30 days
- Marks them EXPIRED
- Logs the change to status history

No manual cleanup needed.

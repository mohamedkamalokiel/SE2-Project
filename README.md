# 🎓 Smart University Management System

A microservices-based university management platform built with **Spring Boot**, **Spring Cloud**, and **PostgreSQL**.

---

## Architecture Overview

```
Client
  │
  ▼
API Gateway (8080)          ← JWT validation, routing
  │
  ├── Auth Service    (8081) ← Registration, login, JWT issuance
  ├── Student Service (8082) ← Student CRUD, search
  ├── Course Service  (8083) ← Courses + Enrollment
  ├── Attendance Svc  (8084) ← Session attendance, summaries
  └── Grades Service  (8085) ← Assessments, GPA, transcripts
  
Service Registry (8761)     ← Eureka — service discovery
PostgreSQL       (5432)     ← One DB per service
```

---

## Modules

| Service | Port | Database | Key Features |
|---|---|---|---|
| **Auth** | 8081 | university_auth | Register, Login, JWT, Roles (ADMIN/INSTRUCTOR/STUDENT) |
| **Student** | 8082 | university_students | CRUD, search, pagination, department filter |
| **Course** | 8083 | university_courses | Course CRUD, enrollment, waitlist, capacity |
| **Attendance** | 8084 | university_attendance | Mark/bulk attendance, summaries, date ranges |
| **Grades** | 8085 | university_grades | Assessments, weighted average, GPA, transcript |

---

## Quick Start

### Option 1 — Docker (Recommended)

```bash
# Build and start everything
docker-compose up --build

# Shut down
docker-compose down -v
```

### Option 2 — Run Locally

**Prerequisites:** Java 17, Maven 3.9+, PostgreSQL 15

```bash
# 1. Create the databases (or run docker/init-db.sql)
psql -U postgres -f docker/init-db.sql

# 2. Start in order:
cd service-registry && mvn spring-boot:run &
cd api-gateway      && mvn spring-boot:run &
cd auth-service     && mvn spring-boot:run &
cd student-service  && mvn spring-boot:run &
cd course-service   && mvn spring-boot:run &
cd attendance-service && mvn spring-boot:run &
cd grades-service   && mvn spring-boot:run &
```

---

## API Reference

All requests go through the **API Gateway at `http://localhost:8080`**.  
Protected routes require: `Authorization: Bearer <token>`

### Auth
| Method | Path | Role | Description |
|---|---|---|---|
| POST | `/api/auth/register` | Public | Register a new user |
| POST | `/api/auth/login` | Public | Login, returns JWT |

### Students
| Method | Path | Role | Description |
|---|---|---|---|
| POST | `/api/students` | ADMIN | Create student |
| GET | `/api/students` | Any | List all (paginated) |
| GET | `/api/students/{id}` | Any | Get by ID |
| GET | `/api/students/search?query=` | Any | Search |
| PUT | `/api/students/{id}` | ADMIN, INSTRUCTOR | Update |
| DELETE | `/api/students/{id}` | ADMIN | Soft-delete |

### Courses & Enrollment
| Method | Path | Role | Description |
|---|---|---|---|
| POST | `/api/courses` | ADMIN, INSTRUCTOR | Create course |
| GET | `/api/courses` | Any | List all |
| POST | `/api/courses/{id}/enroll` | Any | Enroll student |
| DELETE | `/api/courses/{id}/enroll/{studentId}` | Any | Drop course |
| GET | `/api/courses/{id}/enrollments` | ADMIN, INSTRUCTOR | View roster |

### Attendance
| Method | Path | Role | Description |
|---|---|---|---|
| POST | `/api/attendance` | ADMIN, INSTRUCTOR | Mark single |
| POST | `/api/attendance/bulk` | ADMIN, INSTRUCTOR | Mark entire class |
| GET | `/api/attendance/student/{sid}/course/{cid}` | Any | Student history |
| GET | `/api/attendance/summary/student/{sid}/course/{cid}` | Any | % summary |

### Grades
| Method | Path | Role | Description |
|---|---|---|---|
| POST | `/api/grades` | ADMIN, INSTRUCTOR | Submit grade |
| PUT | `/api/grades/{id}` | ADMIN, INSTRUCTOR | Update grade |
| GET | `/api/grades/student/{sid}/course/{cid}` | Any | Student grades |
| GET | `/api/grades/transcript/{studentId}` | Any | Full transcript + GPA |

---

## Cross-Cutting Concerns

### AOP (Aspect-Oriented Programming)
Each service contains a `LoggingAspect` that provides:
- **Method entry logging** — logs method name and arguments
- **Return value logging** — logs successful completions
- **Exception logging** — logs errors with messages
- **Performance timing** — logs execution time in ms

### Security
- **JWT-based stateless auth** — tokens issued by auth-service
- **Gateway-level validation** — token verified before forwarding
- **Role headers propagated** — `X-User-Id` and `X-User-Role` injected per request
- **Controller-level authorization** — each endpoint enforces allowed roles

### Database Isolation
Each microservice has its own PostgreSQL database — no shared schema.

---

## Project Structure

```
smart-university/
├── pom.xml                    ← Parent POM
├── docker-compose.yml
├── docker/
│   ├── init-db.sql            ← Creates all 5 databases
│   └── Dockerfile.template
├── service-registry/          ← Eureka Server
├── api-gateway/               ← Spring Cloud Gateway + JWT filter
├── auth-service/              ← Auth + User management
├── student-service/           ← Student module
├── course-service/            ← Course + Enrollment module
├── attendance-service/        ← Attendance module
└── grades-service/            ← Grades + Transcript module
```

---

## Tech Stack

| Layer | Technology |
|---|---|
| Language | Java 17 |
| Framework | Spring Boot 3.2 |
| Cloud | Spring Cloud 2023 (Eureka, Gateway, Feign) |
| Security | Spring Security + JWT (jjwt 0.11.5) |
| AOP | Spring AOP + AspectJ |
| Database | PostgreSQL 15 |
| ORM | Spring Data JPA / Hibernate |
| Build | Maven 3.9 |
| Container | Docker + Docker Compose |
| Utilities | Lombok, Bean Validation |

---

## Important Notes

1. **Change the JWT secret** in all `application.yml` files before deploying.
2. The `GlobalExceptionHandler` in auth-service should be **copied** into each service's `config` package.
3. The `LoggingAspect` in student-service should be **copied** into each service's `aop` package.
4. Student IDs are auto-generated as `STU-{year}-{sequence}`.
5. Enrollment automatically switches to `WAITLISTED` when a course is at capacity.
6. GPA is calculated using the standard 4.0 scale.

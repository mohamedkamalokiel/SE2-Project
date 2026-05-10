# UniSys Frontend

A modern dark-UI frontend for the Smart University Management System.

## Pages

| File | Description |
|---|---|
| `login.html` | Sign in page with JWT auth |
| `register.html` | Account registration with role selection |
| `dashboard.html` | Overview with stats and quick actions |
| `students.html` | Student CRUD, search, pagination |
| `courses.html` | Course browser, enrollment, capacity view |
| `attendance.html` | Mark / bulk attendance, summary, session roster |
| `grades.html` | Submit grades, view assessments, transcript + GPA |

## How to Run

### Option 1 — Open directly in browser
Just open `login.html` in your browser. No build step needed.

> ⚠️ Your backend must be running at `http://localhost:8080` (the API Gateway).

### Option 2 — Simple dev server (no CORS issues)
```bash
cd frontend
npx serve .
# or
python3 -m http.server 3000
```
Then open http://localhost:3000/login.html

## API Configuration

The API base URL is set in `shared.js`:
```js
const API = 'http://localhost:8080';
```
Change it if your gateway runs on a different host or port.

## CORS

Make sure your Spring API Gateway allows `http://localhost:3000` (or wherever you serve the frontend).
Add this to your gateway's `application.yml`:
```yaml
spring:
  cloud:
    gateway:
      globalcors:
        corsConfigurations:
          '[/**]':
            allowedOrigins: "http://localhost:3000"
            allowedMethods: "*"
            allowedHeaders: "*"
```

## Auth Flow

1. Register or log in → JWT stored in `localStorage`
2. All API calls in `shared.js` → `apiFetch()` automatically attaches `Authorization: Bearer <token>`
3. 401 responses auto-redirect to `login.html`
4. Role stored in localStorage drives what buttons/forms are visible per page

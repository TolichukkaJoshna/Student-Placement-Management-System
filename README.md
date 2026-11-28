# Student Placement Management System

A campus placement office app: React frontend, Spring Boot 3.5 REST API, and MySQL (`placement_db`).

The UI talks only to live APIs. Hibernate creates **only** the tables this app needs (`students`, `companies`, `placement_drives`, `applications`) with `ddl-auto: update`. It never drops your database.

## What you need on Windows

- Java 21 or newer (`java -version`)
- Node.js 18+ (`node -v`)
- MySQL 8 with a database named `placement_db`
- Internet access the first time Maven Wrapper downloads Maven

Maven is **not** required globally. Use `mvnw.cmd` in the `backend` folder.

## 1. Create the database (once)

In MySQL Workbench or `mysql`:

```sql
CREATE DATABASE IF NOT EXISTS placement_db;
```

Do not drop existing unrelated tables. This application will add its own tables when it starts.

## 2. Configure MySQL credentials (required)

Passwords are **not** stored in Git.

**Option A — local YAML file (easiest)**

1. Copy `backend/src/main/resources/application-local.yml.example`
2. Save it as `backend/src/main/resources/application-local.yml`
3. Replace `YOUR_MYSQL_PASSWORD` with your real MySQL password (leave empty if root has no password)
4. Start with `.\start.ps1` so the `local` profile loads that file

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/placement_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
    username: root
    password: YOUR_MYSQL_PASSWORD
```

`application-local.yml` is gitignored.

**Option B — environment variables (PowerShell)**

```powershell
$env:DB_URL = "jdbc:mysql://localhost:3306/placement_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = "YOUR_MYSQL_PASSWORD"
```

## 3. Run the backend

```powershell
cd backend
.\mvnw.cmd test
.\start.ps1
```

Equivalent without the helper script:

```powershell
cd backend
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=local"
```

API base: `http://localhost:8080`

| Resource | Endpoints |
| --- | --- |
| Students | `GET/POST /api/students`, `GET/PUT/DELETE /api/students/{id}` |
| Companies | `GET/POST /api/companies`, `GET/PUT/DELETE /api/companies/{id}` |
| Drives | `GET/POST /api/drives`, `GET/PUT/DELETE /api/drives/{id}` |
| Applications | `GET/POST /api/applications`, `PUT /api/applications/{id}/status`, `DELETE /api/applications/{id}` |
| Dashboard | `GET /api/dashboard/stats` |

Student search: `GET /api/students?q=ada&branch=CSE`  
Drive filter: `GET /api/drives?status=UPCOMING&q=engineer`

Backend tests use an in-memory H2 database so they do not touch MySQL.

## 4. Run the frontend

```powershell
cd frontend
npm install
npm run dev
```

Open `http://localhost:5173`. Vite proxies `/api` to port 8080, so you do not need to hardcode an API URL locally.

Optional: copy `frontend/.env.example` to `frontend/.env` and set `VITE_API_URL` if the API is not on the same origin.

## 5. Use the app

1. Add students (search and branch filter work on the Students page).
2. Add companies.
3. Create a placement drive (role, minimum CGPA, eligible branches, date, status).
4. Submit applications. The API rejects ineligible branch/CGPA combinations.
5. Change application status from Applied → Shortlisted → Interview → Selected/Rejected.
6. Open Dashboard for live statistics.

## Project layout

```
backend/   Java 21 + Spring Boot 3.5.16 (Web, Data JPA, Validation)
frontend/  React + Axios + Vite
```

Backend layers: `controller` → `service` → `repository` / JPA entities, plus Bean Validation and a global error handler. CORS allows `http://localhost:5173` and `http://localhost:3000`.


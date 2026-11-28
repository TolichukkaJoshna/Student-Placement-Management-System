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

## Deployment

### Backend (JAR)

```powershell
cd backend
.\mvnw.cmd -DskipTests package
java -jar target\placement-backend-1.0.0.jar
```

On the server, set:

- `DB_URL` — JDBC URL of MySQL (`placement_db`)
- `DB_USERNAME` / `DB_PASSWORD`
- `SERVER_PORT` (optional, default `8080`)
- `CORS_ORIGINS` — comma-separated frontend origins, for example `https://your-frontend.example.com`

Keep `spring.jpa.hibernate.ddl-auto=update` for simple campus installs, or switch to a migration tool later. Never use `create-drop` against production MySQL.

### Frontend (static files)

```powershell
cd frontend
npm install
$env:VITE_API_URL = "https://api.your-domain.com"
npm run build
```

Host the `frontend/dist` folder with IIS, Nginx, or any static host. Point `VITE_API_URL` at the public API URL **before** `npm run build`.

Example Nginx location for a same-origin API:

```
location /api/ { proxy_pass http://127.0.0.1:8080/api/; }
location / { root /var/www/placement; try_files $uri /index.html; }
```

### Cloud notes

- Provision MySQL, create `placement_db`, and pass credentials as **secrets**, never as committed files.
- Build the backend with Java 21.
- Open the API port only to the frontend origin you listed in `CORS_ORIGINS`.

## If something fails

| Problem | What to check |
| --- | --- |
| Frontend banner about connection | Backend not running, or CORS/API URL wrong |
| Access denied for user | `application-local.yml` password or `DB_PASSWORD` |
| Unknown database `placement_db` | Create the database; the app will not drop or recreate the whole server |
| Port 8080 in use | `$env:SERVER_PORT = "8081"` then restart backend |
| Java version errors | Install JDK 21+ and ensure `java -version` sees it |

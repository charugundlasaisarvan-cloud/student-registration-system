# Multi-Step Registration Workflow (Wizard UI)

This project is a review-ready full-stack application for a student registration workflow. It demonstrates:

- Problem understanding and workflow identification
- Normalized PostgreSQL schema design
- Spring Boot backend with JWT authentication and role-based access
- FastAPI API Gateway as a single client entry point
- Beautiful frontend wizard UI for login, signup, and multi-step application submission
- End-to-end integration between frontend, gateway, backend, and database

## Modules

- `frontend/` - HTML, CSS, and JavaScript UI
- `gateway/` - FastAPI gateway and static file host
- `backend/` - Spring Boot microservice
- `db/` - PostgreSQL schema and seed data
- `docs/` - project explanation for review

## Review Mapping

1. Problem Identification & Frontend UI - `docs/problem-understanding.md`, `frontend/`
2. API Gateway (FastAPI) - `gateway/main.py`
3. Backend (Spring Boot, JWT, CRUD, RBAC) - `backend/`
4. Database Design (PostgreSQL) - `db/schema.sql`, `docs/data-modeling.md`
5. System Integration - `frontend/` + `gateway/` + `backend/` + `db/`

## Recommended Demo Flow

1. Open login page
2. Register a new student account
3. Login and receive JWT through the gateway
4. Fill the 4-step registration wizard
5. Submit the application
6. View application list
7. Login as admin and review all submissions

## Default Accounts

After loading `db/seed.sql`:

- Admin email: `admin@college.edu`
- Admin password: `Admin@123`
- Student email: `student@college.edu`
- Student password: `Student@123`

## Run Order

1. Start PostgreSQL and create database `registration_db`
2. Run `db/schema.sql`
3. Run `db/seed.sql`
4. Start Spring Boot backend on port `8001`
5. Start FastAPI gateway on port `8000`
6. Open `http://127.0.0.1:8000`

If you use `docker-compose`, PostgreSQL now loads `db/schema.sql` and `db/seed.sql` automatically on first startup of a fresh volume.

## Fast Review Notes

- The gateway is the only client-facing service
- JWT is generated and validated in Spring Boot
- Role-based authorization supports `ADMIN` and `STUDENT`
- Schema is normalized to avoid repeated student/application data
- The UI is intentionally polished for presentation

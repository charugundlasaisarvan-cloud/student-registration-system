# 1. Problem Understanding

## Problem Statement

Students must submit a multi-step registration application through a guided workflow. The system should securely authenticate users, store structured academic and personal data, support admin review, and integrate frontend, API gateway, backend, and PostgreSQL.

## Functional Requirements

- User registration and login
- JWT-based authentication
- Role-based access for `ADMIN` and `STUDENT`
- Multi-step registration wizard UI
- Create, read, update, and delete registration applications
- Track application status
- Validate required fields
- Centralized API access using FastAPI gateway
- Persistent storage in PostgreSQL

## Core Entities

- User
- Role
- Student Profile
- Registration Application
- Application Review Metadata

## Key Data Variables

- User name
- Email
- Password hash
- Role
- Phone number
- Date of birth
- Gender
- Address
- Course
- Department
- Semester
- Enrollment year
- Guardian name
- Previous qualification
- Application status
- Submitted timestamp
- Reviewed timestamp

## Workflow

1. User registers
2. User logs in
3. Student fills personal details
4. Student fills academic details
5. Student fills contact and guardian details
6. Student reviews and submits the application
7. Admin reviews applications and updates status


# 2. Data Modeling, Classification, and Normalization

## Initial Unnormalized Design

An early draft might store everything in one table:

`student_registration_raw`

- student_name
- email
- password
- role
- phone
- dob
- gender
- address
- course
- department
- semester
- enrollment_year
- guardian_name
- qualification
- status
- reviewed_by
- reviewed_at

### Problems

- User and application data are mixed
- Review data is repeated
- Authentication data is coupled with profile data
- One user cannot cleanly own multiple applications

## SQL vs NoSQL Classification

### PostgreSQL

Use PostgreSQL for:

- users
- student_profiles
- registration_applications

### Why SQL

- Highly structured form data
- Strong relationships
- Need for constraints and foreign keys
- Suitable for transactional CRUD workflows

### MongoDB

Use MongoDB in the complete architecture for:

- activity logs
- uploaded content metadata
- embeddings for semantic search

### Why NoSQL

- Flexible schema for logs and content
- Better for large text, event data, and embeddings
- Natural fit for vector-search extension

## Normalization

### 1NF

- All attributes become atomic
- No repeating groups

### 2NF

- Non-key attributes depend on the whole primary key
- Profile data separated from application records

### 3NF

- Remove transitive dependencies
- Review metadata stays with the application
- Authentication data stays in `users`

## Final Normalized Relational Schema

### `users`

- `id` PK
- `full_name`
- `email` unique
- `password_hash`
- `role`
- `created_at`

### `student_profiles`

- `id` PK
- `user_id` FK -> users.id
- `phone`
- `date_of_birth`
- `gender`
- `address_line`
- `city`
- `state`
- `postal_code`
- `guardian_name`

### `registration_applications`

- `id` PK
- `user_id` FK -> users.id
- `course_name`
- `department_name`
- `semester`
- `enrollment_year`
- `previous_qualification`
- `statement_of_purpose`
- `status`
- `submitted_at`
- `reviewed_at`

## Why Normalization Helped

- Removed redundancy
- Reduced update anomalies
- Improved data integrity
- Made authentication, profile, and application responsibilities clear


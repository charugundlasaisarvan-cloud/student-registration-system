# 3. Architecture and Justification

## Architecture

Frontend -> FastAPI Gateway -> Spring Boot -> PostgreSQL

## Role of Each Layer

### Frontend

- Presents login, signup, dashboard, and wizard UI
- Sends all API calls only to the gateway

### FastAPI Gateway

- Single entry point for client requests
- Simplifies routing
- Handles frontend hosting
- Can aggregate or transform responses later

### Spring Boot

- Business logic
- JWT authentication
- Role-based access control
- CRUD operations
- Validation

### PostgreSQL

- Stores relational student and application data with integrity constraints

## Why API Gateway Is Needed

- Hides internal backend URLs from the client
- Simplifies CORS and security management
- Gives one consistent endpoint to the frontend
- Makes future microservice expansion easier

## Future MongoDB + Vector Search Extension

For the complete academic requirement, a Node.js service can later be added for:

- content logs
- student activity trails
- semantic search over FAQs and policy documents

Embeddings can be stored in MongoDB for natural-language retrieval using cosine similarity.


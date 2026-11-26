# Repair Eligibility Platform

Starter monorepo for a repair-eligibility workflow.

## Stack
- Backend: Java 21, Spring Boot 3, Maven
- Frontend: React 18, TypeScript, Vite
- Local infrastructure: PostgreSQL, Redis, RabbitMQ

## Prerequisites
- Docker Desktop / Docker Engine with Compose
- JDK 21
- Node.js 20+ and npm
- Maven (or use `./mvnw` after adding the Maven Wrapper)

## 1. Start local infrastructure
```bash
docker compose up -d
docker compose ps
```

Services:
- PostgreSQL: `localhost:5432` (`repair_app` / `repair_user` / `repair_password`)
- Redis: `localhost:6379`
- RabbitMQ AMQP: `localhost:5672`
- RabbitMQ management UI: http://localhost:15672 (`repair_user` / `repair_password`)

Stop services:
```bash
docker compose down
```
Remove local database data too:
```bash
docker compose down -v
```

## 2. Start the backend
```bash
cd backend
mvn spring-boot:run
```
Backend: http://localhost:8080
Health check: http://localhost:8080/api/health

## 3. Start the frontend
In another terminal:
```bash
cd frontend
npm install
npm run dev
```
Frontend: http://localhost:5173

## Configuration
The backend reads connection settings from environment variables, with local defaults in
`backend/src/main/resources/application.yml`. Do not use the committed development
credentials in shared or production environments. Set strong secrets through environment
variables for deployed environments.

## Team workflow
1. Clone the repository.
2. Start Docker Compose.
3. Run the backend and frontend using the commands above.
4. Create feature branches and open pull requests.

## Current scope
This is an initial runnable scaffold. Repair eligibility, plan validity, brand liability,
and approval rules must be implemented from the approved BRD and plan terms; no business
rules have been assumed in this starter.

# Repair Eligibility Platform

Starter monorepo for a repair-eligibility workflow.

## Tech Stack

- **Backend:** Java 21, Spring Boot 3, Maven
- **Frontend:** React 18, TypeScript, Vite
- **Database:** PostgreSQL 16
- **Cache:** Redis 7
- **Message Broker:** RabbitMQ
- **Containerization:** Docker and Docker Compose
- **Web Server:** Nginx

## Prerequisites

- Docker Desktop / Docker Engine with Docker Compose
- JDK 21 (for local development)
- Node.js 20+ and npm (for local development)
- Maven (for local backend development)

## 1. Run the Complete Application Using Docker (Recommended)

Make sure Docker Desktop is running.

From the project root directory, execute:

```bash
docker compose up --build -d
```

Check container status:

```bash
docker compose ps
```

The following services will start:

| Service | URL / Port |
|---|---|
| Frontend | http://localhost:8081 |
| Backend | http://localhost:8080 |
| Backend Health | http://localhost:8080/api/health |
| PostgreSQL | localhost:5432 |
| Redis | localhost:6379 |
| RabbitMQ AMQP | localhost:5672 |
| RabbitMQ Management UI | http://localhost:15672 |

### Demo Login (Local Development Only)

- **Email:** admin@demo.com
- **Password:** Demo@12345

The demo user is initialized when the backend runs with the `dev` profile.

### View Logs

View all service logs:

```bash
docker compose logs
```

View backend logs:

```bash
docker compose logs backend
```

View frontend logs:

```bash
docker compose logs frontend
```

### Stop the Application

```bash
docker compose down
```

To remove containers and local database/cache/message-broker data:

```bash
docker compose down -v
```

**Warning:** The `-v` option permanently removes the Docker volumes and their stored data.

## 2. Run Locally for Development

If you want to run the backend and frontend outside Docker, start only the infrastructure services first.

### Start Infrastructure

From the project root:

```bash
docker compose up -d postgres redis rabbitmq
```

### Start Backend

Open a terminal:

```bash
cd backend
mvn spring-boot:run
```

Backend URL:

http://localhost:8080

Health check:

http://localhost:8080/api/health

### Start Frontend

Open another terminal:

```bash
cd frontend
npm install
npm run dev
```

Frontend URL:

http://localhost:5173

The Vite development server proxies API requests to the backend on port 8080.

## 3. Configuration

The backend reads its connection settings from environment variables, with local development defaults in:

`backend/src/main/resources/application.yml`

Docker Compose configures the backend to communicate with PostgreSQL, Redis, and RabbitMQ using their Docker service names.

**Security Notes:**

- Default credentials are intended only for local development.
- Do not use demo credentials in staging or production.
- Use strong environment-specific secrets for deployed environments.
- Do not commit `.env` files or production credentials.
- Do not enable the `dev` profile in production.

## 4. Team Workflow

1. Clone the repository.
2. Create a feature branch.
3. Start the required services.
4. Implement and test your assigned module.
5. Commit your changes.
6. Push the branch and open a pull request.

## 5. Current Scope

This is an initial runnable scaffold.

Repair eligibility, plan validity, brand liability, and approval rules must be implemented using the approved Business Requirements Document (BRD) and plan terms.

No unapproved business rules have been assumed in this starter project.

## 6. Repository

GitHub: https://github.com/simpi1237/repair-eligibility-platform
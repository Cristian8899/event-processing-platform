# Distributed Event Processing Platform

A distributed, event-driven backend platform for ingesting, processing, analyzing, and searching security events in real time.

---

## Architecture

The system is built using a microservices architecture with asynchronous communication via Kafka.

### Services

* **api-gateway**
  Central entry point handling routing, request tracing, and rate limiting

* **auth-service**
  Handles authentication, JWT issuance, and user management

* **event-service**
  Accepts and stores incoming events in PostgreSQL and publishes them to Kafka

* **processing-service**
  Consumes events asynchronously, performs analysis and scoring, manages retries and DLQ

* **search-service**
  Provides querying capabilities using Elasticsearch

* **infra**
  Docker-based infrastructure (PostgreSQL, Kafka, Redis, Elasticsearch)

---

## Tech Stack

* Java 17
* Spring Boot 3
* Spring Security (JWT)
* Spring Cloud Gateway
* Spring Kafka
* PostgreSQL
* Redis
* Elasticsearch
* Docker / Docker Compose

---

## Features

### Authentication & Security

* JWT-based authentication
* Role-based access control (ADMIN, ANALYST)
* Secured endpoints using Spring Security
* Method-level authorization with `@PreAuthorize`

### Event Processing Pipeline

* Asynchronous event ingestion via Kafka
* Idempotent consumer design (Redis-based)
* Retry mechanism with backoff strategy
* Dead Letter Queue (DLQ) for failed events
* Event status lifecycle management

### Data & Search

* PostgreSQL for persistence
* Elasticsearch for indexing and querying
* Filtering by severity, event type, and text search

### Gateway & Infrastructure

* Centralized API Gateway
* Request ID propagation across services
* Redis-based rate limiting
* Dockerized infrastructure

### Observability

* Structured logging
* Request tracing via headers
* Actuator health endpoints

---

## System Flow

Client → API Gateway → Auth Service → JWT issued
↓
Client → API Gateway → Event Service → PostgreSQL
↓
Kafka
↓
Processing Service
↓
PostgreSQL (update) + Elasticsearch (index)
↓
Search Service → Client

---

## Running the Project

### 1. Start Infrastructure

```bash
docker compose -f ./infra/docker-compose.yml up -d
```

### 2. Start Services

```bash
cd services/auth-service && ./mvnw spring-boot:run
cd services/event-service && ./mvnw spring-boot:run
cd services/processing-service && ./mvnw spring-boot:run
cd services/search-service && ./mvnw spring-boot:run
cd services/api-gateway && ./mvnw spring-boot:run
```

---

## Running Tests

```bash
cd services/auth-service && ./mvnw test
cd services/event-service && ./mvnw test
cd services/processing-service && ./mvnw test
cd services/search-service && ./mvnw test
```

---

## API Documentation

Swagger UI:

* http://localhost:8081/swagger-ui/index.html
* http://localhost:8082/swagger-ui/index.html
* http://localhost:8084/swagger-ui/index.html

---

## Example Usage

* Register → `POST /auth/register`
* Login → `POST /auth/login`
* Create Event → `POST /events`
* Search Events → `GET /search?severity=HIGH`

---

## Project Structure

```
services/
  api-gateway/
  auth-service/
  event-service/
  processing-service/
  search-service/

infra/
  docker-compose.yml

docs/
shared/
```

---

## Future Improvements

* Distributed tracing (OpenTelemetry / Zipkin)
* Circuit breakers (Resilience4j)
* Kubernetes deployment
* CI/CD pipeline (GitHub Actions)
* Integration and contract testing

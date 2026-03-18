# GhostWatch — Event-Driven Incident Management Platform

Real-time incident management system with Kanban board, event-driven architecture, observability stack, and analytics dashboard.

![Java](https://img.shields.io/badge/Java-21-orange) ![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2-green) ![Angular](https://img.shields.io/badge/Angular-17-red) ![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-blue) ![RabbitMQ](https://img.shields.io/badge/RabbitMQ-3-orange) ![Redis](https://img.shields.io/badge/Redis-7-red)

## Tech Stack

**Backend:** Java 21, Spring Boot 3.2, Spring Security (JWT), PostgreSQL, Redis, RabbitMQ, WebSocket (STOMP/SockJS), Flyway, OpenAPI, Bucket4j, Micrometer/Prometheus

**Frontend:** Angular 17 (standalone), Angular Material, CDK Drag & Drop, Chart.js, STOMP WebSocket

**Infrastructure:** Docker Compose, Prometheus, Grafana, multi-stage Dockerfiles, Nginx reverse proxy

**Testing:** JUnit 5, Mockito, Testcontainers, MockMvc

**CI/CD:** GitHub Actions (build → test → OWASP scan → Docker build & push to GHCR)

## Architecture

```
┌──────────┐     ┌──────────────┐     ┌──────────┐
│ Angular  │────▶│ Spring Boot  │────▶│PostgreSQL│
│ Frontend │     │   REST API   │     │ tsvector │
└──────────┘     │              │     └──────────┘
     ▲           │  WebSocket   │────▶┌──────────┐
     │           │  Rate Limit  │     │  Redis   │
     │           └──────┬───────┘     │  Cache   │
     │                  │             └──────────┘
     │           ┌──────▼───────┐
     └───────────│  RabbitMQ    │────▶┌──────────┐
   (real-time)   │ Topic Exch.  │     │Prometheus│
                 └──────────────┘     │ Grafana  │
                                      └──────────┘
```

## Features

### Core
- **JWT Authentication** — Register, login, role-based access (Admin/Manager/Engineer)
- **Incident CRUD** — Create, update, assign, with full audit trail
- **Kanban Board** — Drag-and-drop status transitions across 4 columns
- **Event-Driven** — RabbitMQ publishes status/create/assign events to notification and audit consumers
- **Real-Time Updates** — WebSocket pushes board changes to all connected clients
- **SLA Tracking** — Auto-calculated deadlines by priority with breach detection
- **Analytics Dashboard** — Charts for status/priority distribution, SLA breaches, avg resolution time

### Advanced
- **Full-Text Search** — PostgreSQL `tsvector` with weighted search (title A, description B), GIN index, auto-updating trigger
- **Redis Caching** — TTL-based cache for dashboard stats (2min) and incident detail (10min) with write-through eviction
- **Rate Limiting** — Bucket4j token bucket: 100 req/min API, 10 req/min auth (anti-brute-force)
- **Audit Timeline** — Visual activity timeline on incident detail with event type icons, user attribution, and inline comments
- **RBAC** — Admin panel for user management, role-based route guards, `@PreAuthorize` on destructive endpoints
- **Observability** — Prometheus metrics (request rate, p95 latency, JVM heap, HikariCP pools) + pre-built Grafana dashboard

### Engineering
- **Testing** — Unit tests (JUnit 5 + Mockito), integration tests (Testcontainers with real PostgreSQL + RabbitMQ), controller tests (MockMvc)
- **CI/CD** — GitHub Actions: build → test → OWASP dependency check → Docker build & push to GHCR
- **ADRs** — 4 Architecture Decision Records documenting why RabbitMQ over Kafka, JWT over sessions, Redis over Caffeine, tsvector over Elasticsearch

## Quick Start

```bash
# Start all services (app + monitoring)
docker-compose up -d

# Frontend:           http://localhost:4200
# Backend API:        http://localhost:8080/api
# Swagger UI:         http://localhost:8080/swagger-ui.html
# Prometheus:         http://localhost:9090
# Grafana:            http://localhost:3000 (admin/ghostwatch)
# RabbitMQ Mgmt:      http://localhost:15672 (guest/guest)
```

## Development

```bash
# Backend
cd backend && mvn spring-boot:run

# Frontend
cd frontend && npm install && ng serve

# Run tests
cd backend && mvn verify
```

## API Endpoints

| Method | Path | Description | Auth |
|--------|------|-------------|------|
| POST | `/api/auth/register` | Register new user | Public |
| POST | `/api/auth/login` | Authenticate | Public |
| GET | `/api/incidents` | List with filters | Bearer |
| POST | `/api/incidents` | Create incident | Bearer |
| GET | `/api/incidents/{id}` | Get by ID | Bearer |
| PUT | `/api/incidents/{id}` | Update incident | Bearer |
| PATCH | `/api/incidents/{id}/status` | Update status | Bearer |
| DELETE | `/api/incidents/{id}` | Delete incident | ADMIN/MANAGER |
| GET | `/api/incidents/search?q=` | Full-text search | Bearer |
| GET | `/api/incidents/{id}/timeline` | Audit timeline | Bearer |
| GET | `/api/incidents/stats` | Dashboard stats | Bearer |
| GET | `/api/users` | List users | Bearer |
| PATCH | `/api/users/{id}/role` | Update role | ADMIN |
| GET | `/actuator/prometheus` | Metrics | Public |

## Architecture Decision Records

| ADR | Decision | Key Trade-off |
|-----|----------|---------------|
| [001](docs/adr/001-event-driven-architecture.md) | RabbitMQ over Kafka | Simplicity vs throughput |
| [002](docs/adr/002-jwt-authentication.md) | JWT over sessions | Stateless vs instant revocation |
| [003](docs/adr/003-caching-strategy.md) | Redis over Caffeine | Shared cache vs zero-infra |
| [004](docs/adr/004-fulltext-search.md) | tsvector over Elasticsearch | No extra infra vs search power |

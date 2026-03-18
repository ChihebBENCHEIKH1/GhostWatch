# GhostWatch — Event-Driven Incident Management Platform

Real-time incident management system with a Kanban board, event-driven architecture, and analytics dashboard.

## Tech Stack

**Backend:** Java 21, Spring Boot 3.2, Spring Security (JWT), PostgreSQL, Redis, RabbitMQ, WebSocket (STOMP/SockJS), Flyway, OpenAPI

**Frontend:** Angular 17 (standalone), Angular Material, CDK Drag & Drop, Chart.js, STOMP WebSocket

**Infrastructure:** Docker Compose, multi-stage Dockerfiles, Nginx reverse proxy

## Architecture

```
┌──────────┐     ┌──────────────┐     ┌──────────┐
│ Angular  │────▶│ Spring Boot  │────▶│PostgreSQL│
│ Frontend │     │   REST API   │     └──────────┘
└──────────┘     │              │     ┌──────────┐
     ▲           │  WebSocket   │────▶│  Redis   │
     │           └──────┬───────┘     └──────────┘
     │                  │
     │           ┌──────▼───────┐
     └───────────│  RabbitMQ    │
   (real-time)   │ Topic Exch.  │
                 └──────────────┘
```

## Features

- **JWT Authentication** — Register, login, role-based access (Admin/Manager/Engineer)
- **Incident CRUD** — Create, update, assign, with full audit trail
- **Kanban Board** — Drag-and-drop status transitions across 4 columns
- **Event-Driven** — RabbitMQ publishes status/create/assign events to notification and audit consumers
- **Real-Time Updates** — WebSocket pushes board changes to all connected clients
- **SLA Tracking** — Auto-calculated deadlines by priority with breach detection
- **Analytics Dashboard** — Charts for status/priority distribution, SLA breaches, avg resolution time
- **Filtered Pagination** — Server-side filtering by status, priority, and assignee

## Quick Start

```bash
# Start all services
docker-compose up -d

# Frontend: http://localhost:4200
# Backend API: http://localhost:8080/api
# Swagger UI: http://localhost:8080/swagger-ui.html
# RabbitMQ Management: http://localhost:15672
```

## Development

```bash
# Backend
cd backend && mvn spring-boot:run

# Frontend
cd frontend && npm install && ng serve
```

## API Endpoints

| Method | Path | Description |
|--------|------|-------------|
| POST | `/api/auth/register` | Register new user |
| POST | `/api/auth/login` | Authenticate |
| GET | `/api/incidents` | List with filters |
| POST | `/api/incidents` | Create incident |
| GET | `/api/incidents/{id}` | Get by ID |
| PUT | `/api/incidents/{id}` | Update incident |
| PATCH | `/api/incidents/{id}/status` | Update status |
| DELETE | `/api/incidents/{id}` | Delete incident |
| GET | `/api/incidents/stats` | Dashboard stats |

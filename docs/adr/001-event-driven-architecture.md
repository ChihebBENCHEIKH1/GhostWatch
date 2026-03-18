# ADR-001: Event-Driven Architecture with RabbitMQ

## Status
Accepted

## Context
Incident state changes (creation, status transitions, assignments) need to trigger side effects: notifications, audit logging, real-time UI updates, and potentially future integrations (Slack, PagerDuty). These side effects should not block the main request-response cycle or create tight coupling between services.

## Decision
Use RabbitMQ with a topic exchange for asynchronous event publishing. Each incident state change publishes an event message. Independent consumers handle notifications and audit logging.

## Alternatives Considered

### Apache Kafka
- **Pros:** Higher throughput, event replay, partitioned log
- **Cons:** Overkill for our scale (~100 events/min), heavier operational burden, requires Zookeeper/KRaft
- **Verdict:** Over-engineered for a single-service system. Kafka shines in multi-service, high-throughput scenarios.

### Spring Events (ApplicationEventPublisher)
- **Pros:** Zero infrastructure, in-process
- **Cons:** Not durable (lost on crash), no retry, can't scale consumers independently
- **Verdict:** Too fragile for production incident management where losing a notification is unacceptable.

### Database polling
- **Pros:** Simple, uses existing infrastructure
- **Cons:** Latency (polling interval), database load, complex consumer coordination
- **Verdict:** Anti-pattern for real-time systems.

## Consequences
- **Positive:** Decoupled consumers, durable messages, easy to add new consumers (Slack, email)
- **Positive:** Real-time WebSocket updates are driven by message consumption, not polling
- **Negative:** Additional infrastructure dependency (RabbitMQ)
- **Negative:** Eventual consistency — UI may briefly show stale state
- **Mitigation:** Docker Compose handles RabbitMQ provisioning; TTL caching handles staleness

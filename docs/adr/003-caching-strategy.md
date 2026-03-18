# ADR-003: Redis Caching with TTL-Based Eviction

## Status
Accepted

## Context
The dashboard stats endpoint aggregates data across all incidents (COUNT, GROUP BY, AVG). As incident volume grows, these queries become expensive. The incident detail page is read-heavy with infrequent updates.

## Decision
Use Redis as a caching layer with Spring Cache abstraction. Two cache regions with different TTLs:
- `dashboard-stats`: 2-minute TTL (acceptable staleness for aggregate data)
- `incident-detail`: 10-minute TTL (individual incident reads)

All write operations (create, update, status change, delete) evict affected caches immediately.

## Alternatives Considered

### In-memory cache (Caffeine)
- **Pros:** No infrastructure, sub-millisecond access
- **Cons:** Per-instance cache (not shared), cold start on deploy, memory pressure on JVM
- **Verdict:** Works for single-instance dev, but breaks in multi-instance production.

### No caching (optimize queries)
- **Pros:** Always consistent, simpler
- **Cons:** PostgreSQL aggregate queries don't scale well beyond 100K rows without materialized views
- **Verdict:** Insufficient for a dashboard that users refresh frequently.

### Materialized views
- **Pros:** Database-level solution, no external dependency
- **Cons:** REFRESH MATERIALIZED VIEW is expensive, scheduling complexity
- **Verdict:** Better for truly large datasets. Redis is more flexible for our use case.

## Consequences
- **Positive:** Dashboard loads in <50ms after cache warm-up (vs 200-500ms for cold queries)
- **Positive:** Reduced database load during high-traffic periods
- **Negative:** Brief staleness window (max 2 min for stats, 10 min for details)
- **Negative:** Cache invalidation complexity — must evict on every write path
- **Mitigation:** Aggressive eviction on writes ensures consistency for the user who made the change

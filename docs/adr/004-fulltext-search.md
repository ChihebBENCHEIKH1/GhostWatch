# ADR-004: PostgreSQL Full-Text Search over Elasticsearch

## Status
Accepted

## Context
Users need to search incidents by title and description keywords. Search should be fast, support natural language queries, and rank results by relevance.

## Decision
Use PostgreSQL's built-in full-text search with `tsvector`, `plainto_tsquery`, and a GIN index. Weighted search: title (weight A) > description (weight B). Auto-updating trigger on INSERT/UPDATE.

## Alternatives Considered

### Elasticsearch
- **Pros:** Best-in-class search, faceted search, fuzzy matching, highlighting
- **Cons:** Heavy infrastructure (JVM-based, 2GB+ RAM), operational complexity (cluster management, index mapping), data sync lag
- **Verdict:** The right choice for >1M documents or complex search requirements. Over-engineered for our ~10K incident scale.

### LIKE / ILIKE queries
- **Pros:** Zero setup
- **Cons:** No index usage (full table scan), no relevance ranking, no stemming
- **Verdict:** Unacceptable performance beyond 1K rows.

### Application-level filtering
- **Pros:** Simple
- **Cons:** Loads all data into memory, no scalability
- **Verdict:** Anti-pattern.

## Consequences
- **Positive:** Zero additional infrastructure — leverages existing PostgreSQL
- **Positive:** GIN index provides fast lookups even at scale
- **Positive:** Automatic trigger keeps search vectors in sync
- **Negative:** Limited compared to Elasticsearch (no fuzzy matching, no facets)
- **Negative:** Search quality degrades for non-English content
- **Mitigation:** Can migrate to Elasticsearch later if search requirements grow. The API contract (`GET /search?q=`) is infrastructure-agnostic.

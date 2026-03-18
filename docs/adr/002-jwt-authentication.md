# ADR-002: JWT-Based Stateless Authentication

## Status
Accepted

## Context
The application needs authentication for API access. The frontend is a separate Angular SPA communicating via REST APIs, and the architecture should support horizontal scaling without session affinity.

## Decision
Use JWT (JSON Web Tokens) with Spring Security for stateless authentication. Access tokens (24h) for API calls, refresh tokens (7d) for renewal. Tokens stored in localStorage on the client, sent via Authorization Bearer header.

## Alternatives Considered

### Session-based with Redis
- **Pros:** Easy revocation, familiar pattern
- **Cons:** Requires session affinity or shared store, additional Redis dependency for auth
- **Verdict:** Adds complexity for a system that already uses Redis for caching. JWT is simpler for an SPA.

### OAuth 2.0 / OpenID Connect
- **Pros:** Industry standard, supports SSO, delegates auth complexity
- **Cons:** Requires identity provider setup (Keycloak, Auth0), overkill for a single-app system
- **Verdict:** Would be the right choice for a multi-app enterprise environment, but over-engineered here.

### API Keys
- **Pros:** Simple
- **Cons:** No user identity, no expiration, poor security posture
- **Verdict:** Not suitable for a user-facing application.

## Consequences
- **Positive:** Stateless — any backend instance can validate tokens without shared state
- **Positive:** Angular interceptor pattern is clean and well-supported
- **Negative:** Token revocation is not instant (must wait for expiry)
- **Negative:** Token size is larger than session IDs
- **Mitigation:** Short access token TTL (24h) limits exposure window. Refresh token rotation planned for v2.

# Scope

What we deliberately leave out of the kata, and where each item would go if this were production.

| Area | Kata stance | If prod |
|---|---|---|
| Pagination | `/products` returns all | Cursor or offset/limit if catalog grows |
| API versioning | Single unversioned namespace | `/v1/...` from day one |
| Multi-currency / FX | Single implicit currency | Currency on Money type + FX service |
| Tax rules location | In code (kata-suitable) | Temporal store with applicable periods + versioning |
| Rounding helper shape | `roundUpToFiveCents` (single rule) | Generic `roundUp(amount, increment)` if a second rule appears |
| Coupons / promotions | Not modelled | Applied before tax, with their own rules engine |
| Retries / circuit breaker | Single attempt | Resilience4j retry (backoff + jitter) + circuit breaker |
| Connect / read timeouts | Defaults | Explicit, per-environment |
| Distributed tracing | Micrometer Tracing in-process (no exporter); `traceId` / `spanId` in MDC | Micrometer Tracing → OTel collector export |
| Structured logging | Logback pattern with MDC | JSON encoder for Loki / Elastic |
| HTTP payload logging | Not enabled — envelope-only on both surfaces (method, path/url, status, duration) | Toggle via `CommonsRequestLoggingFilter.setIncludePayload(true)` on inbound + a `logPayload` sibling on the outbound interceptor; standardised at team level |
| Internationalization | English code; énoncé translated via glossary | — (kata-level concern only) |
| Persistence | None — stateless compute | DB if invoices need history / audit |
| Authentication & authorization | None | OIDC / mTLS depending on caller |
| Rate limiting | None | Gateway-level (e.g. Kong, NGINX, API Gateway) |
| Catalog caching | None | Caffeine TTL cache + conditional GET (`ETag`) |
| Metrics | None | Request rate, latency p50/p95/p99, error rate per endpoint |
| Containerization | None | Docker images + `docker-compose` for local; CI builds image |
| CI | None | Lint, test, package, container build |

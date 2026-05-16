# Decisions

## Infrastructure & stack

Meta-principle — version policy. PoCs/katas: pick latest stable. Step back one version only if release is <3 months old with known issues.

### Spring Boot 4.0.x

Latest stable (4.0.6, April 2026). First-class Java 25 support. Built-ins we want: Bean Validation, `RestClient`, `ProblemDetail`.

Alternatives: Micronaut, Quarkus (less reviewer familiarity); Javalin / Helidon SE (loses Spring ecosystem).

### Java 25 LTS

Latest LTS, ~8 months mature. Pattern matching, record patterns, sealed types useful for tax-rule modelling.

Alternatives: Java 21 LTS (older, no benefit here); Java 24 non-LTS (dominated by 25).

### Mock catalog as a separate Spring Boot app

Real HTTP call exercises the outbound logging requirement properly.

Alternatives: WireMock (test-time only); static JSON in same app (blurs external-API boundary).

### Mock catalog seeded from static JSON

The mock catalog app loads `catalog.json` from `src/main/resources/` at startup (Jackson) into an in-memory list, and serves it via REST.

Rationale: the mock's job is to *behave like* an external catalog API. A backing dataset served via HTTP is the closest analogue. Reviewers find the seed in one obvious place; editing doesn't recompile.

Alternatives:
- Programmatic (`@Configuration` returning `List.of(...)`). Defensible — fewer moving parts. Rejected because it leans toward "Java demo" rather than "external system".
- Profile-driven datasets (minimal default vs rich test). Over-engineered for kata scope; one well-chosen dataset covers all tax cases.

Dataset details: see `mock-catalog/README.md`.

### Build tool: Maven

Spring Boot starter parent + standard plugin set. The lowest-friction choice for an unknown reviewer.

Cover email flags the choice as unilateral and offers Gradle on request.

Alternatives:
- Gradle (Kotlin DSL). Defensible for a known modern audience — leaner build files, faster incrementals. Rejected here because reviewer stack is unknown and Maven readability is universal.

### Outbound HTTP client: `RestClient`

Used for the invoicing-api → mock-catalog call. Spring 6.1+ synchronous client; fluent API; the current default for new sync code.

Alternatives:
- `RestTemplate`. In maintenance mode since Spring 6.1 — using it in new code invites the "why" question.
- `WebClient`. Reactive. Forcing it into a sync call requires `.block()`, which is a code smell when there's no reactive pipeline upstream or downstream.

### HTTP logging stack

| Concern | Choice |
|---|---|
| Correlation | Micrometer Tracing → OTel (in-process; W3C `traceparent`; `traceId`/`spanId` auto-injected into MDC) |
| Inbound log line | `CommonsRequestLoggingFilter` (Spring-provided) |
| Outbound log line | `ClientHttpRequestInterceptor` on `RestClient` — method, url, status, duration |
| Payload logging | Not enabled — `CommonsRequestLoggingFilter.setIncludePayload(true)` on the inbound side, named `logEnvelope`/future-`logPayload` seam on the outbound interceptor |
| Log format | Logback pattern, includes `%X{traceId}` / `%X{spanId}` so the correlation is visible on every line |
| Correlation header | W3C `traceparent` only; no custom `X-Correlation-Id` |

Dependencies: `spring-boot-starter-actuator`, `spring-boot-micrometer-tracing-opentelemetry`, `spring-boot-opentelemetry`, `micrometer-tracing-bridge-otel`. No exporter — traces stay in-process; the MDC reflection in each log line is the visible demonstration that one request keeps a single `traceId` across the inbound filter and the outbound interceptor.

Rationale: correlation comes from the standards-based path (Micrometer Tracing). Inbound logging uses the framework-provided `CommonsRequestLoggingFilter` rather than a hand-rolled filter — the few rough edges (logger category locked to the filter class, before+after pair of lines per request, payload-after-read semantics) are accepted as the cost of using the standard. Outbound has no framework-provided equivalent for `RestClient`, so the interceptor is hand-written; it is structured around a `logEnvelope` method so a future `logPayload` is the obvious sibling.

Alternatives:
- Hand-rolled inbound `OncePerRequestFilter`. Defensible (Spring lacks a clean app-level toggle for `RestClient` outbound; symmetry would argue for matching shape on inbound). Rejected: when a framework affordance exists with the same outcome, choosing the bespoke shape invites the "why not Commons?" question in review.
- Hand-rolled `X-Correlation-Id` over MDC, no Micrometer Tracing. Rejected: in 2026 on Spring Boot 4, framework-provided trace context is the idiomatic answer; rolling our own would invite "why not Micrometer?" in review.
- Tomcat access log for inbound. Rejected: container-specific; kata stays app-level for portability.
- OTel logging exporter (spans-as-logs, zero custom code). Defensible — the strongest "I used the standard" answer — but span-shaped output competes with the two explicit log lines that are the artefact the reviewer is grading. Rejected on signal grounds.

For payload logging in prod, see `scope.md`.

### OpenAPI: springdoc-openapi

Dependency `springdoc-openapi-starter-webmvc-ui`. Spec generated at runtime from controllers + Bean Validation + Jackson schemas; served at `/v3/api-docs` (JSON) and `/swagger-ui.html` (UI).

Augmentation:
- `@Operation(summary = ..., description = ...)` per controller method
- `@ApiResponses` listing the relevant error-model error codes per endpoint (e.g. `/products/{id}` declares 404 `PRODUCT_NOT_FOUND`)
- `ProblemDetail` schema is picked up automatically; the `code` extension documented on each `@ApiResponse`

Rationale: at 3 endpoints there's nothing a hand-written spec could express that the records + annotations don't already encode.

Alternatives:
- Hand-written `openapi.yaml`. Defensible for contract-first APIs published before implementation, or when codegen tooling owns the spec. Rejected at kata scope — adds drift risk without adding signal.

### `invoicing-api` kept as one module; package layout split-ready

`invoicing-api` stays a single Maven module — no `invoicing-domain` / `invoicing-api` split (the option considered in the layered-architecture section). Sub-packages (`controller/`, `domain/`, `catalog/`, `config/`) align with where module boundaries would land — splitting later is mechanical, no code reshuffling. The narrow port already enforces the dep direction; a build-level split now would be Maven ceremony with no current payoff.

(`mock-catalog` is a separate sibling module under the parent pom — that's the external-system seam, a different concern.)

## Architecture & code style

### Layered architecture with a narrow port on outbound

Packages `controller/` → `domain/` ← `catalog/`, plus `config/` for wiring. The catalog adapter sits behind a domain-owned `CatalogClient` port — `domain/` has zero imports from `catalog/` and is otherwise Spring/Jackson/Jakarta-free, except `@Service` on the two domain services (`ArticleService`, `InvoiceService`).

Rationale: broad hex doesn't pay off at this size. The narrow port exists to break the package cycle that would otherwise form — `catalog → domain` (return types) and `domain → catalog` (client injection).

Alternatives:
- Full hex (ports on both sides). Rejected: ceremony exceeds payoff at one adapter, three endpoints.
- No port. Rejected: package cycle, dishonest layering.
- Module split for build-enforced purity. Rejected: needs full hex or contaminates the domain classpath.

### Distinct product types

Five domain types instead of one:

| Type | Purpose | Key fields |
|---|---|---|
| `CatalogProduct` | What the upstream catalog returns; no TTC | id, label, type, imported, netPrice |
| `Article` | Sellable form exposed via `/products`; catalog data enriched with tax | catalog fields + grossPrice + tax breakdown |
| `Basket` | Purchase intent — the basket the customer sends | `List<BasketItem>` (non-empty) |
| `BasketItem` | One requested item, pre-resolution | productId, quantity |
| `BasketLine` | Internal resolved line (intermediate inside `InvoiceService`) | article, quantity |
| `InvoiceLine` | Purchased line on the issued invoice | article, quantity, lineNet, lineGross, lineTaxes |

Controller-layer DTOs are separate, named `*Request` / `*Response`. Mapping is intentionally near-1:1 in places (the shapes happen to converge); the isolation is the point — domain can evolve without breaking the wire contract, and vice versa.

Rationale: the énoncé uses *produit* in three contexts (upstream catalog response, our listing response, basket entry). Collapsing them into one type forces a nullable TTC field, hides the upstream/downstream boundary, and conflates "what we received" with "what we expose".

Alternatives:
- One `Product` type with nullable / optional fields per context. Rejected — hides which fields are populated when, and weakens the type system at the boundary that matters most.

### DTO mapping: records + manual, factory-on-target

Most domain ↔ DTO mappings live as a static factory method on the target type (e.g. `ArticleResponse.from(Article)`). No mapping library.

Exception for wire-DTO → domain across the upstream seam: the factory lives on the source (`CatalogProductDto.toDomain()`). Putting it on the target would force `domain → catalog` in the signature, restoring the cycle the narrow port breaks.

Rationale: with ~4 mapping surfaces (catalog DTO → `CatalogProduct`, `Article` ↔ `ArticleResponse`, `BasketRequest` → `Basket`, `Invoice` → `InvoiceResponse`), every mapper is a one-liner constructor call. Generated mappers would add build-time machinery without a payoff. The isolation chosen in distinct product types reads more deliberately as hand-written code.

Alternatives:
- **MapStruct**. Pays off at scale (30+ DTOs, nested merging, complex collection handling). Rejected at kata size: annotation-processor weight without benefit, generated code less discoverable in review.
- **Dedicated `*Mapper` class**. Defensible — easier to find a single home for "all mapping logic". Rejected because factory-on-target keeps the mapping co-located with the type it produces; better grep behaviour for "what makes an Article".

### Error model: `ProblemDetail` + closed error-code set

All error responses returned as `application/problem+json` using Spring's `ProblemDetail`, produced by a single `@RestControllerAdvice`. A `code` extension property carries the closed domain error-code enumeration.

Closed code set:

| Code | HTTP | Trigger |
|---|---|---|
| `PRODUCT_NOT_FOUND` | 404 | Single-product endpoint, unknown id |
| `BASKET_EMPTY` | 400 | Validation rejects an empty basket |
| `BASKET_PRODUCT_NOT_FOUND` | 400 | Basket references an id not in the catalog |
| `CATALOG_UNAVAILABLE` | 502 | Outbound call to the mock catalog fails or times out |
| `VALIDATION_FAILED` | 400 | Bean Validation errors, aggregated with field-level details |
| `INTERNAL_ERROR` | 500 | Catch-all; no stack in body; trace context in MDC links to logs |

Rationale: RFC 7807 is the standard for HTTP error payloads; Spring Boot 4 ships it natively. A custom envelope would reinvent it and break consumers expecting `application/problem+json`. The `code` extension turns the API's error contract into a closed, enumerated set.

Alternatives:
- **Spring defaults** (`@ResponseStatus` exceptions, default error response). Rejected: too thin, no domain codes, no consistent shape.
- **Custom envelope** (`{code, message, details[]}`). Rejected: duplicates `ProblemDetail` without adding signal, off-standard for any HTTP client.

### Validation: three-layer

Three layers, three concerns:

1. **HTTP boundary** — Bean Validation on request DTOs via `@Valid` on `@RequestBody`. Catches shape errors (`@NotEmpty` on basket lines, `@NotNull` / `@Positive` on `productId` and `quantity`). `MethodArgumentNotValidException` mapped to `VALIDATION_FAILED` by the error-model advice, with field-level details.
2. **Service** — domain lookups Bean Validation can't perform. Resolving a basket against the catalog: unknown id → `BasketProductNotFoundException` → `BASKET_PRODUCT_NOT_FOUND` 400.
3. **Domain invariants** — constructor guards on boundary records. `Money` rejects negative amounts and scales > 2; `CatalogProduct` rejects non-positive ids and blank labels. Derived records (`Article`, `Basket`, `Invoice`, `InvoiceLine`, etc.) stay validator-free — their fields are already trusted by construction from the boundary types.

Rationale: Bean Validation guards shape, service guards semantics that need data, domain constructors guarantee the types themselves. Coalescing the three would mix concerns and make any one of them harder to extend.

Alternatives:
- Bean Validation only at controller, no domain invariants. Rejected — internal code could construct invalid `Money` / `BasketLine`; types stop carrying meaning.
- Validation entirely in domain constructors. Rejected — loses field-level error reporting; one exception per bad input, instead of an aggregated list.

### Declarative catalog client (`@HttpExchange`)

The outbound catalog client is a `CatalogApi` interface with `@GetExchange` methods; Spring 6.1's `HttpServiceProxyFactory` builds the proxy on top of the configured `RestClient` (which carries the outbound logging interceptor). A small `DefaultCatalogClient` façade wraps the proxy, maps DTO → domain, and translates HTTP errors: 404 on the single-product endpoint → `Optional.empty()`, any other 4xx/5xx → `CatalogUnavailableException`. The façade also implements the domain-side `CatalogClient` port, so callers in `domain/` depend only on the port, never on the adapter.

Rationale: on Spring Boot 4 the declarative shape is the idiomatic answer for a typed client to a named upstream. The façade is where the error contract lives, so the interface stays a pure HTTP description.

Alternatives:
- **Imperative `RestClient` calls** (previous shape). Rejected: invites the "why not `@HttpExchange`?" question, and bundles HTTP, mapping, and error handling into one class.
- **`RestClient.defaultStatusHandler` for all error mapping**. Defensible — moves error translation closer to the wire. Rejected because the 404-as-`Optional.empty()` case reads more clearly as a single try/catch in the façade than as a status handler that throws-then-recovers.

## Functional rules

### BigDecimal, scale=2 at boundaries

Higher precision allowed during computation; tax results normalised via the rounding rule. Display rounding mode `HALF_EVEN`.

### Round up to 0.05 per tax, before summing

`roundUpToFiveCents(amount)` applied to each tax independently.

Impl: `value.multiply(20).setScale(0, CEILING).divide(20)`.

### Tax model: named taxes with applicability predicates

Three `Tax` enum values, each carrying `(code, rate, appliesTo)`:

| Code | Rate | Applies to |
|---|---|---|
| `book_vat` | 10% | `type == BOOK` |
| `default_vat` | 20% | `type ∉ {BOOK, FOOD, MEDICATION}` |
| `import_tax` | 5% | `imported` |

A `Tax` exposes a `computeFor(CatalogProduct)` operation that returns `Optional<TaxAmount>` — present when the predicate matches (rate applied to net price, rounded per the rounding rule), empty otherwise. The registry IS the enum: `Tax.values()` enumerates the full set. Per-product computation folds over the values; per-tax rounding is naturally encoded.

**`default_vat` predicate uses an exhaustive switch over `ProductType`**: each value is mapped explicitly to applies / does not apply. Adding a new `ProductType` becomes a compile error until the matrix is updated — tax rules shouldn't change silently when the product taxonomy grows.

Rationale: the énoncé describes each tax as a named thing (*"chacune des taxes est arrondi"*); modelling them that way matches the vocabulary, makes per-tax rounding literal, and turns "adding a future tax" into "adding an entry" rather than touching the math. A category→rate map would force separate codepaths for VAT vs import.

Storage: static in code, suitable for the kata. Production direction in `scope.md` (temporal store with applicable periods + versioning).

Invoice breakdown: each invoice line carries `List<TaxAmount(code, amount)>` filtered to non-zero entries. Invoice totals can group by tax code for the summary section.

Alternatives:
- **Category → rate map** with a separate import surcharge constant. Rejected: parallel codepaths for VAT vs import, and "rate" is not a first-class concept — adding a future tax with different applicability touches the math rather than the data.
- **Sealed interface with one type per tax**. Defensible — even more first-class. Rejected as ceremony at three taxes; enum + predicate captures the same shape with less code.

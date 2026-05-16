# standalone-invoicing-api

Tech Lead Java kata: standalone Java API that exposes products with TTC prices and turns a basket into an invoice (per-line + totals HT/TTC/taxes), with traceability on inbound + outbound HTTP.

## Stack

- Java 25, Spring Boot 4.0, Maven (wrapper included)
- `RestClient` for outbound HTTP, Micrometer Tracing for correlation
- Bean Validation, RFC 7807 error responses
- springdoc-openapi for the OpenAPI spec + Swagger UI

## Modules

| Module | Purpose | Port |
|---|---|---|
| `invoicing-api` | The API under test — lists products with TTC, turns baskets into invoices | 8080 |
| `mock-catalog` | Upstream product catalog (12 products served over HTTP) | 8081 |

## Running

The two apps run side by side. Start `mock-catalog` first so `invoicing-api` has something to fetch from.

In terminal 1:

```sh
./mvnw spring-boot:run -pl mock-catalog
```

In terminal 2:

```sh
./mvnw spring-boot:run -pl invoicing-api
```

Then:

- API: `http://localhost:8080`
- OpenAPI JSON: [http://localhost:8080/v3/api-docs](http://localhost:8080/v3/api-docs)
- Swagger UI: [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)

## Endpoints

| Method | Path | Description |
|---|---|---|
| `GET` | `/products` | All products with computed TTC and tax breakdown |
| `GET` | `/products/{id}` | One product by id |
| `POST` | `/invoices` | Submit a basket, receive an invoice (per-line + totals) |

## Tests

```sh
./mvnw test
```

- **Unit** — dense on tax math (`Money`, `Tax`, `ArticleService`, `InvoiceService`)
- **Slice** — `@WebMvcTest` for controllers + error advice; `MockRestServiceServer` for the catalog client
- **End-to-end** — `invoicing-api` against a live `mock-catalog` on a random port

For a quick manual smoke against the running apps, run [`scripts/manual-test.sh`](scripts/manual-test.sh) — it exercises every endpoint and every error code.

## Documentation

| Doc | Purpose |
|---|---|
| [`docs/decisions.md`](docs/decisions.md) | Accepted decisions with rationale and alternatives |
| [`docs/scope.md`](docs/scope.md) | Deliberate cuts and where each would live in prod |
| [`docs/open-questions.md`](docs/open-questions.md) | Spec assumptions to validate |
| [`docs/glossary.md`](docs/glossary.md) | FR↔EN naming pinning |
| [`mock-catalog/README.md`](mock-catalog/README.md) | Mock catalog dataset and rationale |

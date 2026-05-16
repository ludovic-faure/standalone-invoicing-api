# mock-catalog

Spring Boot app that mocks the upstream product catalog. Backs the standalone API by exposing a small, hand-picked dataset over HTTP.

## Endpoints

| Method | Path | Description |
|---|---|---|
| `GET` | `/products` | Full list of products |
| `GET` | `/products/{id}` | Single product by id |

## Dataset

12 products, deliberately constructed so the standalone API's tax-rounding behaviour (described in the kata énoncé) exercises every row of the rounding table at least once across the three named taxes. The dataset favours demonstrability over realism.

### Products

| id | label | type | imported | net price | tax breakdown (raw → rounded) | total tax | gross price |
|---|---|---|---|---|---|---|---|
| 1  | Bottled water 1.5L                  | FOOD       | no  | 1.20  | —                                                | 0.00 | 1.20  |
| 2  | Aspirin 500mg (20 tablets)          | MEDICATION | no  | 4.00  | —                                                | 0.00 | 4.00  |
| 3  | Le Petit Prince (paperback)         | BOOK       | no  | 9.50  | book VAT 0.95 → **0.95**                         | 0.95 | 10.45 |
| 4  | Belgian dark chocolate bar          | FOOD       | yes | 19.00 | import tax 0.95 → **0.95**                       | 0.95 | 19.95 |
| 5  | Mediterranean Cookbook              | BOOK       | no  | 9.90  | book VAT 0.99 → **1.00**                         | 1.00 | 10.90 |
| 6  | French press coffee maker           | OTHER      | no  | 5.00  | default VAT 1.00 → **1.00**                      | 1.00 | 6.00  |
| 7  | Ceramic mug, white                  | OTHER      | no  | 5.05  | default VAT 1.01 → **1.05**                      | 1.05 | 6.10  |
| 8  | Travel notebook A5                  | OTHER      | no  | 5.10  | default VAT 1.02 → **1.05**                      | 1.05 | 6.15  |
| 9  | Imported herbal syrup               | MEDICATION | yes | 19.80 | import tax 0.99 → **1.00**                       | 1.00 | 20.80 |
| 10 | Imported Scotch whisky 700ml        | OTHER      | yes | 20.00 | default VAT 4.00 → **4.00**; import 1.00 → **1.00** | 5.00 | 25.00 |
| 11 | Imported English novel (hardback)   | BOOK       | yes | 20.20 | book VAT 2.02 → **2.05**; import 1.01 → **1.05** | 3.10 | 23.30 |
| 12 | Imported perfume 50ml               | OTHER      | yes | 20.40 | default VAT 4.08 → **4.10**; import 1.02 → **1.05** | 5.15 | 25.55 |

### Rounding-table coverage

The énoncé's rounding rows, mapped to the products that exercise them:

| Rounding row    | Book VAT (10%) | Default VAT (20%) | Import tax (5%)       |
|---|---|---|---|
| 0.95 → 0.95     | #3             | —                 | #4                    |
| 0.99 → 1.00     | #5             | —                 | #9                    |
| 1.00 → 1.00     | —              | #6, #10           | #10                   |
| 1.01 → 1.05     | —              | #7                | #11                   |
| 1.02 → 1.05     | —              | #8                | #12                   |

Two products also demonstrate the same rounding behaviour at scaled magnitudes — confirming the rule isn't hard-wired to the énoncé's example values:

- #11 — book VAT 2.02 → 2.05 (same rounding shape as 1.02 → 1.05, at 2×)
- #12 — default VAT 4.08 → 4.10 (same rounding shape as 1.02 → 1.05, at 4×)

### Deliberately omitted

- **Noise products.** Random-priced filler would dilute the design. Every product here targets a rounding case or a tax-free baseline (essentials).
- **A book at net price 10.00.** Would give the book VAT an exact-value match on the 1.00 → 1.00 row, but that row is already covered (default VAT #6 / #10, import tax #10), and unit tests in the standalone API exercise every (tax × rounding row) combination at the math level.
- **A currency field.** The kata API uses a single implicit currency; surfacing one in the upstream catalog would be inconsistent.

## How to run

```sh
./mvnw spring-boot:run -pl mock-catalog
```

Listens on port `8081`. Override with `--server.port=<n>`.

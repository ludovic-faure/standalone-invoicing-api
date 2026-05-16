#!/usr/bin/env bash
# Manual smoke tests for the standalone-invoicing-api.
#
# Prereqs (in separate terminals, from repo root):
#   ./mvnw spring-boot:run -pl mock-catalog
#   ./mvnw spring-boot:run -pl invoicing-api
#
# Optional: `jq` for pretty-printed JSON. Falls back to raw output if absent.
#
# To exercise the CATALOG_UNAVAILABLE path: stop mock-catalog (Ctrl+C) and
# re-run — cases 1–4 and 7 will return 502; 5 and 6 still pass (validation
# runs before the catalog call).

set -u
BASE="${BASE:-http://localhost:8080}"

hr() { printf '\n=== %s ===\n' "$1"; }

req() {
    # $1=label, $2=method, $3=path, $4=body (optional)
    local label=$1 method=$2 path=$3 body=${4:-}
    hr "$label  →  $method $path"
    if [ -z "$body" ]; then
        curl -sS -o /tmp/body.json -w 'HTTP %{http_code}\n' \
            -X "$method" "$BASE$path"
    else
        curl -sS -o /tmp/body.json -w 'HTTP %{http_code}\n' \
            -X "$method" "$BASE$path" \
            -H 'Content-Type: application/json' \
            --data "$body"
    fi
    if command -v jq >/dev/null; then jq . /tmp/body.json; else cat /tmp/body.json; echo; fi
}

req "1. List products"                              GET  /products
req "2. Get product 3 (book, non-imported)"         GET  /products/3
req "3. Get unknown product (expect 404)"           GET  /products/9999
req "4. Post a valid invoice"                       POST /invoices \
    '{"lines":[{"productId":3,"quantity":1},{"productId":7,"quantity":1},{"productId":10,"quantity":1}]}'
req "5. Post empty basket (expect BASKET_EMPTY)"    POST /invoices \
    '{"lines":[]}'
req "6. Post invoice with quantity=0"               POST /invoices \
    '{"lines":[{"productId":1,"quantity":0}]}'
req "7. Post invoice with unknown productId"        POST /invoices \
    '{"lines":[{"productId":9999,"quantity":1}]}'

hr "Done"

# Glossary — French ↔ English

Énoncé is French; code is English. Pinning translations keeps naming consistent.

| French | English (code) | English (prose) | Notes |
|---|---|---|---|
| produit (upstream catalog) | `CatalogProduct` | catalog product | raw shape from the mock catalog API — no TTC |
| produit (sellable) | `Article` | article | catalog data + computed TTC + tax breakdown; what `/products` returns. Word not in énoncé — introduced for clarity |
| (entrée du panier, requête) | `BasketItem` | basket item | requested item before catalog resolution (product id + quantity) |
| ligne du panier | `BasketLine` | basket line | resolved basket entry inside `InvoiceService` (article + quantity) |
| ligne de facture | `InvoiceLine` | invoice line | purchased line on the issued invoice, with computed line totals |
| importation / importé | `imported` (boolean) | imported | adjective in code |
| nourriture | `ProductType.FOOD` | food | |
| médicaments | `ProductType.MEDICATION` | medication | énoncé plural; enum value singular per Java convention |
| livres | `ProductType.BOOK` | book | énoncé plural; enum value singular for consistency |
| autres | `ProductType.OTHER` | other | |
| prix hors taxe / prix HT | `netPrice` | HT (net) | `priceExcludingTax` considered, rejected as verbose |
| prix TTC | `grossPrice` | TTC (gross) | `priceIncludingTax` considered, rejected as verbose |
| TVA (livre / standard) | `Tax.BOOK_VAT`, `Tax.DEFAULT_VAT` | book VAT, default VAT | "default" = catch-all for non-essential, non-book items |
| taxe d'importation | `Tax.IMPORT_TAX` | import tax | énoncé literal; `importSurcharge` / `importDuty` rejected |
| taxe additionnelle | (= `Tax.IMPORT_TAX`) | additional tax | énoncé's "5% taxe additionnelle" is the same as the import tax |
| arrondi (fonction) | `roundUpToFiveCents` | round up to the nearest 0.05 | `roundUpToNearestNickel` rejected as US-specific |
| produits de première nécessité | (conceptual) | essential goods | not a code symbol — describes the 0% VAT category |

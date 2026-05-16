# Énoncé du Kata — Technical Leader Java

> Extraction fidèle du PDF original (`kata.pdf`). Langue d'origine conservée (français).

## Objectif

Nous souhaitons une API **standalone** en Java qui manipule des produits et calcul la facture d'un panier d'achat.

La traçabilité des transactions est importante, **il est donc nécessaire de loguer les actions effectuées, notamment les appels HTTP entrants et sortants**.

## Description

### Produit

Un produit disposant des informations suivantes :

- **identifiant** : entier
- **libellé** : chaine de caractères
- **importation** : booléen
- **type du produit** : les valeurs possibles : nourriture, médicaments, livres ou autres
- **prix hors taxe** : décimal avec 2 chiffres après la virgule

On peut récupérer la liste exhaustive des produits et un produit via son identifiant.

Le référentiel produit est récupéré dans l'API **standalone** en faisant appel à une autre API qui restitue l'entièreté du catalogue produit : cette API **mocké** doit restituer à minima 10 produits.

Lors de la restitution d'un ou des produits depuis l'API **standalone**, le prix TTC d'un produit est bien sûr calculé et restitué en complément des autres informations qui décrivent le produit.

Les règles de calcul des taxes sont décrites dans la suite de l'énoncé.

### Panier

Un panier contient une liste de produits, non vide, avec pour chaque produit la quantité achetée.

On peut envoyer le panier à l'application qui restitue alors la facture, qui contient le calcul des taxes au niveau de chaque produit et au niveau du panier (prix HT et prix TTC).

## Calcul de taxes sur les produits & sur un panier d'achat

- Aucune taxe sur la valeur ajoutée (TVA) n'est appliquée sur les produits de première nécessité, à savoir la nourriture et les médicaments.
- Une taxe sur la valeur ajoutée (TVA) réduite de 10% est appliquée sur les livres.
- Une taxe sur la valeur ajoutée (TVA) normale de 20% est appliquée sur tous les autres produits.
- Une taxe additionnelle de 5% est appliquée sur les produits importés, sans exception (la nourriture et les médicaments sont compris).

Le montant de chacune des taxes est arrondi aux 5 centimes supérieurs, selon la règle suivante :

| Taxe calculée | Taxe imputée |
|---|---|
| 0.95 | 0.95 |
| 0.99 | 1.00 |
| 1.00 | 1.00 |
| 1.01 | 1.05 |
| 1.02 | 1.05 |

Lorsque l'on passe une commande, une facture est émise listant chaque produit ainsi que leur prix TTC (Toute Taxe Comprise).

Au bas de la facture figurent le montant total TTC de la commande ainsi que le montant total des taxes.

Le montant TTC d'un produit est calculé comme suit :

> P_ttc = P_ht + arrondi(P_ht × tva / 100) + arrondi(P_ht × ti / 100)

Avec :

- **P_ttc** : Prix Toute Taxe Comprise
- **P_ht** : Prix hors taxes
- **tva** : Taxe sur la valeur ajoutée
- **ti** : Taxe d'importation
- **arrondi** : Fonction réalisant l'arrondi en respectant la règle énoncée ci-dessus.

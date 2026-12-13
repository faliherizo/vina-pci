# ST-74 — Accès ODBC à un schéma de rapports dé-identifié

| Épopée | Modules | Exigences |
|---|---|---|
| Extraction | `extraction` (comptes ODBC, ST-45), changelogs (schéma `rapports`), client `extraction` | Réponses **E-118**, **E-119**, E-120 (addenda 05) ; B.2.5 ; [ADR 0064](../../../adr/0064-acces-odbc-schema-de-rapports-desidentifie.md) ; dépend de ST-70 |

## Récit
En tant qu'analyste de la direction PCI, je veux relier Excel ou Power BI à la base par ODBC pour extraire les données de
surveillance, afin de produire mes analyses sans demander d'export à chaque fois.

## Validation au regard du besoin
- **E-118** : B.2.5 demeure applicable ; notre solution de rechange (ADR 0049) ne la remplace pas.
- **E-119** : les extractions ne nécessitent **pas** de données nominatives : un schéma dé-identifié satisfait le besoin sans
  affaiblir le chiffrement du nom et du NAM (ADR 0040).

## Critères d'acceptation
| ID | Critère | Test |
|---|---|---|
| CA-1 | Le schéma `rapports` expose des vues par sujet (cas, portages, précautions, éclosions, expositions, dénominateurs) sans nom, NAM, identifiant d'usager, date de naissance complète ni texte libre ; l'usager y figure par un pseudonyme stable par tenant. | `SchemaRapportsTest` (inspection des colonnes, sur chaque moteur) |
| CA-2 | Le pilote (`extraction.odbc.gerer`) crée le compte ODBC du tenant ; le mot de passe est montré une fois ; révocation et rotation ; tout est journalisé. | `ComptesOdbcControllerTest`, `PageExtraction.test.tsx` |
| CA-3 | Le compte ne lit que le schéma `rapports` et que les rangées de son tenant ; toute écriture ou lecture d'une table est refusée. | `CompteOdbcIsolationTest` (Testcontainers) |
| CA-4 | La documentation donne la chaîne de connexion ODBC et un classeur d'exemple. | Revue |

## Statut
À réaliser après ST-70 a et b.

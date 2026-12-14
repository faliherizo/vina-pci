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
| CA-1 | Le schéma `rapports` expose des vues par sujet (cas, portages, précautions, éclosions, expositions, séjours pour les dénominateurs) sans nom, NAM, identifiant d'usager, date de naissance complète ni texte libre ; l'usager y figure par un pseudonyme stable par tenant. | `SchemaRapportsTest` (catalogue PostgreSQL), `CompteOdbcIsolationTest` (pseudonyme) |
| CA-2 | Le pilote (`extraction.odbc.gerer`) crée le compte ODBC du tenant ; le mot de passe est montré une fois ; révocation et rotation ; tout est journalisé. | `ComptesOdbcControllerTest`, `GestionnairesComptesOdbcTest`, `ComptesOdbcContrat` (doublure et PostgreSQL), `PageComptesOdbc.test.tsx` |
| CA-3 | Le compte ne lit que le schéma `rapports` et que les rangées de son tenant ; toute écriture ou lecture d'une table est refusée. | `CompteOdbcIsolationTest` (Testcontainers) |
| CA-4 | La documentation donne la chaîne de connexion ODBC et un classeur d'exemple. | [Guide](../../../exploitation/acces-odbc-rapports.md) (chaîne, étapes Excel, requête Power Query d'exemple) ; `chaineConnexionOdbc.test.ts` |

## Contrat d'API
| Route | Permission | Réponse |
|---|---|---|
| `GET /api/v1/extraction/comptes-odbc` | `extraction.odbc.gerer` | comptes actifs (sans mot de passe), point d'accès, plafond |
| `POST /api/v1/extraction/comptes-odbc` `{libelle}` | `extraction.odbc.gerer` | 201, `{nom, motDePasse}`, `no-store` ; 422 au plafond de 5 |
| `POST /api/v1/extraction/comptes-odbc/{nom}/renouvellement` | `extraction.odbc.gerer` | 200, `{nom, motDePasse}`, `no-store` ; 404 hors du tenant |
| `POST /api/v1/extraction/comptes-odbc/{nom}/revocation` | `extraction.odbc.gerer` | 204 ; 404 hors du tenant |

## Sécurité
- Tenant tiré de la session de l'API par les procédures de la base, jamais d'un paramètre ; nom de rôle à motif fixe, vérifié deux fois.
- Mot de passe : 256 bits d'aléa, transmis à la base en vérificateur SCRAM-SHA-256 ; jamais journalisé, jamais mis en cache.
- Un compte ODBC qui positionne lui-même `app.locataire_id` ne lit rien d'autre : politique restrictive (`CompteOdbcIsolationTest`).
- La liste des comptes est bornée par le plafond (`@ReferentielBorne`), donc non paginée.
- Le sel des pseudonymes est exclu de l'archive du tenant (portabilité) : l'exporter rendrait la pseudonymisation réversible.
- La destruction d'un tenant supprime aussi les rôles de ses comptes encore actifs (déclencheur, changeset `extraction:008`).

## Statut
**Réalisé le 14 décembre 2026 sur PostgreSQL** ([ADR 0064](../../../adr/0064-acces-odbc-schema-de-rapports-desidentifie.md) accepté) :
changelog `extraction/rapports.sql` (6 changesets), module `extraction` (domaine, application, JPA, API), écran UI-100.
Tests : `CompteOdbcIsolationTest` 15, `SchemaRapportsTest` 7, `ComptesOdbcControllerTest` 9, `ComptesOdbcContrat` 5 × 2,
`GestionnairesComptesOdbcTest` 9, `ValeursComptesOdbcTest` 16, `OdbcInfrastructureTest` 6 ; client : `PageComptesOdbc.test.tsx` 10,
`ComptesOdbcGatewayHttp.test.ts` 2, `chaineConnexionOdbc.test.ts` 1.

Reste à faire :
- vues et comptes ODBC sur SQL Server, avec les lots de ST-70 qui y migrent les modules lus ;
- ouverture du port du SGBD aux postes d'un organisme (décision d'exploitation, [guide](../../../exploitation/acces-odbc-rapports.md)) ;
- tir JMeter des quatre routes (SLO « à mesurer ») ; suite E2E complète et mutations : tirs de nuit.

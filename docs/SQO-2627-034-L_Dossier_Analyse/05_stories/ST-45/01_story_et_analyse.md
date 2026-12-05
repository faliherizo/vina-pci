# ST-45 — Extraction vers Excel et Power BI par clé personnelle (B.2.5)

| Épopée | Modules | Exigences |
|---|---|---|
| Analytique, extraction | `extraction` (nouveau), `analytique`, `commun` (sécurité) | B.2.5 (souhaitable), B.2.4, B.8, B.9.1, B.10.10, B.10.11, B.10.14 ; Q-95 à Q-97 ; [ADR 0049](../../../adr/0049-extraction-excel-par-api-plutot-qu-odbc.md) |

## Récit
En tant qu'analyste en prévention des infections, je veux relier un classeur Excel ou un rapport Power BI aux données de surveillance
et les actualiser en un clic, sans demander un accès à la base de données, afin de produire mes tableaux habituels sans copier
d'exports à la main et sans exposer de renseignements de santé.

## Validation au regard du besoin
- **B.2.5** demande un lien ODBC « configurable aisément » pour extraire des données depuis Excel. Ce lien direct contredit B.10.10
  (nom et NAM chiffrés, illisibles des administrateurs, réponse C-63), B.9.1 et B.10.14 (toute lecture identifiée et consignée), B.8
  (autorisations par rôle) et l'isolation des tenants (ADR 0004). Le [questionnaire](../../06_questions_client/04_questionnaire_dependances_externes.md)
  (Q-95) propose la solution réalisée ici.
- L'intention de B.2.5 est conservée : une adresse et une clé dans Excel (Power Query, « Requête vide ») ou Power BI, puis « Actualiser ».
- Hypothèse sans réponse à Q-97 : les postes atteignent le service en HTTPS (443) ; la passerelle Power BI de l'organisme est hors périmètre.

## Critères d'acceptation
| ID | Critère | Test |
|---|---|---|
| CA-1 | La personne qui détient `extraction.utiliser` émet une clé nommée, valide 30 jours par défaut et 90 au plus ; la clé complète n'est rendue qu'une fois (réponse `no-store`), seule son empreinte est conservée. | `ExtractionControllerTest`, `GestionnairesExtractionTest`, `PageClesExtraction.test.tsx`, E2E `st45-extraction` |
| CA-2 | Présentée en en-tête `Authorization: Bearer`, la clé ouvre `GET /api/v1/analytique/flux/cas` et `/flux/indicateurs/{id}` en CSV dé-identifié (pseudonyme par extraction, aucun nom, NAM ni dossier), dans la portée par installation de la personne. | `ExtractionControllerTest`, `AnalytiqueControllerTest`, E2E |
| CA-3 | La clé n'ouvre aucune autre route (403), et au plus `analytique.lire` parmi les permissions résolues de la personne à chaque requête : sans cette permission, le flux est refusé (403). | `ExtractionControllerTest` |
| CA-4 | Une clé révoquée, expirée, falsifiée ou mal formée est refusée (401) sans dire pourquoi ; la révocation prend effet à la requête suivante. | `ExtractionControllerTest`, `CleExtractionDomaineTest`, `GestionnairesExtractionTest`, E2E |
| CA-5 | Chaque lecture admise est consignée au SIEM (`extraction-lue` : tenant, personne, clé) et la dernière utilisation s'affiche dans la liste. | `ExtractionControllerTest` (journal), `CleExtractionContrat`, E2E |
| CA-6 | Seule la propriétaire voit et révoque ses clés : la clé d'une autre personne est introuvable (404) ; une seconde révocation est refusée (422). | `ExtractionControllerTest`, `GestionnairesExtractionTest` |
| CA-7 | Page `/analytique/extraction` (UI-90) : liste paginée, émission et révocation en modales `<dialog>`, axe-core à 0 dans chaque état, 4 largeurs sans débordement. | `PageClesExtraction.test.tsx`, E2E `st45-extraction` et `ecrans` |

## Règles vérifiables
| ID | Règle | Vérification |
|---|---|---|
| R-1 | Le secret n'apparaît dans aucune trace : `toString()` masqués (`SecretCle`, `JetonCleExtraction`, `VerifierCleExtractionCommande`, `CleEmiseVue`, `CleEmiseReponse`). | `ValeursExtractionTest`, `CleExtractionMappeurTest`, `GestionnairesExtractionTest` |
| R-2 | La clé est cherchée sous la RLS de son tenant ; table `extraction.cle_extraction` à RLS forcée, clé primaire `(locataire_id, id)`. | `CleExtractionAdaptateursTest` (contrat sur PostgreSQL) |
| R-3 | La doublure et l'adaptateur JPA respectent le même contrat. | `CleExtractionContrat` × 2 |

## Conception
- **commun** : `DecodeurCleExtraction` (avant `DecodeurLocataireActif`, dans les deux configurations de jeton) traduit une clé vérifiée
  en session de portée `extraction` ; `ConvertisseurJeton` réduit les permissions à `PorteeExtraction.PERMISSIONS` ;
  `FiltrePorteeExtraction` refuse toute autre route et consigne chaque lecture ; port `VerificationCleExtraction`.
- **extraction** : agrégat `CleExtraction` (émission, admission, révocation par sa seule propriétaire, état) ; port `GenerateurSecret`
  (aléa de 256 bits et empreinte SHA-256) ; persistance Spring Data JPA (ADR 0009), changeset `pci:extraction:001-cles`.
- **analytique** : `FluxExtractionController` réutilise l'export dé-identifié des cas (ST-08) et le résultat d'un indicateur, forcés en CSV.
- **Client** : module `extraction` (page, tableau, deux modales), requête Power Query générée avec la clé en en-tête, jamais dans l'adresse.

## Statut
Réalisée le 5 décembre 2026 sur `feature/st45-extraction-excel`.
- Tests ciblés verts : serveur (domaine, gestionnaires, contrat × 2, contrôleurs, configurations de jeton, `ArchitectureTest`, `ResidenceTest`,
  `ConventionsTestsTest`, `MessagesPariteTest`, `ContratApiDocumentationTest`) ; client `npm run verifier` (1 183 tests, couverture par fichier).
- Couverture des classes nouvelles : 100 % des lignes (domaine : lignes et branches).
- **Non exécutés** : E2E `st45-extraction` et `ecrans` (pile à relancer après la mutation PIT en cours), suite E2E complète, PIT, Stryker.

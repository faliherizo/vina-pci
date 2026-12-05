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
| CA-3 | La clé n'ouvre aucune autre route ni aucun autre verbe (403), et au plus `analytique.lire` parmi les permissions résolues de la personne à chaque requête : sans cette permission, le flux est refusé (403). Si la personne perd `extraction.utiliser` (rôle modifié) ou si le tenant désactive le module `extraction` (MT-10 a), toutes ses clés sont coupées dès la requête suivante (403). | `ExtractionControllerTest`, `ConvertisseurJetonTest`, `PorteeExtractionTest`, pentest `13-cles-extraction` |
| CA-4 | Une clé révoquée, expirée, falsifiée, mal formée, présentée au nom d'un autre tenant ou d'un tenant suspendu est refusée (401) sans dire pourquoi ; la révocation prend effet à la requête suivante, même si une lecture concurrente consigne une utilisation au même moment. | `ExtractionControllerTest`, `DecodeurCleExtractionTest`, `CleExtractionDomaineTest`, `GestionnairesExtractionTest`, `CleExtractionContrat`, pentest, E2E |
| CA-5 | Chaque lecture **servie** (après autorisation, statut inférieur à 400) est consignée au SIEM (`extraction-lue` : tenant, personne, clé, route sans paramètre) ; une lecture refusée ou invalide ne l'est pas. La dernière utilisation s'affiche dans la liste. | `ExtractionControllerTest` (`doitConsignerAuSiemChaqueLectureServie…`, `doitNePasConsignerDeLecture…`), `CleExtractionContrat`, E2E |
| CA-6 | Seule la propriétaire voit et révoque ses clés : la clé d'une autre personne est introuvable (404) ; une seconde révocation est refusée (422). | `ExtractionControllerTest`, `GestionnairesExtractionTest` |
| CA-8 | Une personne détient au plus 10 clés actives : au-delà, l'émission est refusée (422 `extraction.plafond-cles`) jusqu'à ce qu'elle en révoque une. | `ExtractionControllerTest`, `GestionnairesExtractionTest`, `CleExtractionContrat` |
| CA-7 | Page `/analytique/extraction` (UI-90) : liste paginée, émission et révocation en modales `<dialog>`, axe-core à 0 dans chaque état, 4 largeurs sans débordement. | `PageClesExtraction.test.tsx`, E2E `st45-extraction` et `ecrans` |

## Règles vérifiables
| ID | Règle | Vérification |
|---|---|---|
| R-1 | Le secret n'apparaît dans aucune trace : `toString()` masqués (`SecretCle`, `JetonCleExtraction`, `VerifierCleExtractionCommande`, `CleEmiseVue`, `CleEmiseReponse`). | `ValeursExtractionTest`, `CleExtractionMappeurTest`, `GestionnairesExtractionTest` |
| R-2 | La clé est cherchée sous la RLS de son tenant ; table `extraction.cle_extraction` à RLS forcée, clé primaire `(locataire_id, id)`. | `CleExtractionAdaptateursTest` (contrat sur PostgreSQL) |
| R-3 | La doublure et l'adaptateur JPA respectent le même contrat. | `CleExtractionContrat` × 2 |
| R-4 | Révocation et dernière utilisation s'écrivent par deux mises à jour ciblées et conditionnelles (`… WHERE revoquee_le IS NULL`) : une utilisation concurrente n'annule jamais une révocation, et de deux révocations concurrentes la première l'emporte (revue, B-1). | `CleExtractionContrat` (`doitNePasAnnulerUneRevocation…`, `doitGarderLaPremiere…`) |
| R-5 | Les copies des constantes du socle (`PorteeExtraction` : racine des flux, préfixe, permission des clés) restent égales à celles des modules `analytique` et `extraction`. | `PorteeExtractionTest` |

## Conception
- **commun** : `DecodeurCleExtraction` (avant `DecodeurLocataireActif`, dans les deux configurations de jeton) traduit une clé vérifiée
  en session de portée `extraction` ; `ConvertisseurJeton` réduit les permissions à `PorteeExtraction.PERMISSIONS` ;
  `FiltrePorteeExtraction` refuse toute autre route et consigne chaque lecture ; port `VerificationCleExtraction`.
- **extraction** : agrégat `CleExtraction` (émission, admission, révocation par sa seule propriétaire, état) ; port `GenerateurSecret`
  (aléa de 256 bits et empreinte SHA-256) ; persistance Spring Data JPA (ADR 0009), changeset `pci:extraction:001-cles`.
- **analytique** : `FluxExtractionController` réutilise l'export dé-identifié des cas (ST-08) et le résultat d'un indicateur, forcés en CSV.
- **Client** : module `extraction` (page, tableau, deux modales), requête Power Query générée avec la clé en en-tête, jamais dans l'adresse.

## Séquences
**Nominal — Excel actualise le flux des cas.**
1. Power Query envoie `GET /api/v1/analytique/flux/cas?…` avec `Authorization: Bearer pci_ext_<tenant>_<clé>.<secret>`.
2. `DecodeurCleExtraction` reconnaît le préfixe et appelle le port `VerificationCleExtraction` : `VerifierCleExtractionGestionnaire`
   lit la clé sous la RLS de son tenant, compare l'empreinte SHA-256 à temps constant, vérifie l'échéance et la révocation, puis
   consigne la dernière utilisation (mise à jour conditionnelle : refusée si la clé vient d'être révoquée).
3. Session synthétique de portée `extraction` ; `DecodeurLocataireActif` exige un tenant inscrit et actif.
4. `ConvertisseurJeton` résout les permissions de la personne, retire celles des modules désactivés, puis ne garde que
   `analytique.lire`, et seulement si `extraction.utiliser` est encore accordée.
5. `FiltrePorteeExtraction` n'admet que `GET /api/v1/analytique/flux/**` ; `AuthorizationFilter` exige `analytique.lire`.
6. `FluxExtractionController` rend le CSV dé-identifié ; au retour, le filtre consigne `extraction-lue` si le statut est inférieur à 400.

**Erreurs.**
| Cas | Où | Réponse |
|---|---|---|
| Clé mal formée, inconnue, autre tenant, secret faux, échue, révoquée (y compris pendant la lecture) | `DecodeurCleExtraction` | 401, sans motif |
| Tenant non inscrit ou suspendu | `DecodeurLocataireActif` | 401 |
| Autre route, autre verbe | `FiltrePorteeExtraction` | 403 |
| Personne sans `analytique.lire`, sans `extraction.utiliser`, ou module désactivé | `AuthorizationFilter` | 403 |
| Paramètres manquants (programme, période) | contrôleur | 400 (rien n'est consigné au SIEM) |
| Émission au-delà de 10 clés actives | `EmettreCleExtractionGestionnaire` | 422 `extraction.plafond-cles` |
| Révocation d'une clé d'une autre personne / déjà révoquée | `RevoquerCleExtractionGestionnaire` | 404 / 422 |

## MCD local
`CLE_EXTRACTION` (schéma `extraction`, table `cle_extraction`) : `locataire_id` (PK, RLS forcée), `id` (PK), `proprietaire` (sujet),
`libelle` (1 à 80), `empreinte` (SHA-256 hexadécimal, jamais le secret), `emise_le`, `expire_le` (au plus 90 jours après),
`revoquee_le` (nulle tant qu'active), `derniere_utilisation`. Index `(locataire_id, proprietaire, emise_le)`. Aucune clé étrangère
vers un autre schéma (`proprietaire` est une référence logique au sujet d'identité).

## Contrat d'API
| Opération | Permission | Réponses |
|---|---|---|
| `POST /api/v1/extraction/cles` `{libelle, joursValidite?}` | `extraction.utiliser` (jeton de session, jamais une clé) | 201 `{id, cle, expireLe}` `Cache-Control: no-store` · 400 · 403 · 422 plafond |
| `GET /api/v1/extraction/cles?page&taille` | `extraction.utiliser` | 200 page de `{id, libelle, emiseLe, expireLe, etat, revoqueeLe?, derniereUtilisation?}` (jamais la clé) |
| `POST /api/v1/extraction/cles/{cle}/revocation` | `extraction.utiliser` | 204 · 404 autre personne · 422 déjà révoquée |
| `GET /api/v1/analytique/flux/cas?programmeId&debut&fin` | `analytique.lire` (session ou clé) | 200 `text/csv` dé-identifié · 400 · 401 · 403 |
| `GET /api/v1/analytique/flux/indicateurs/{id}?installationId&debut&fin` | `analytique.lire` (session ou clé) | 200 `text/csv` · 400 · 404 |

Détail : [`docs/api/openapi.json`](../../../api/openapi.json) ; SLO : [`sli-slo-sla.md`](../../../performance/sli-slo-sla.md) ;
plan de charge : `perf/plans/st45.jmx`.

## Grille OWASP
| Risque | Statut | Contrôle | Test |
|---|---|---|---|
| API1 Autorisation au niveau objet | Applicable | Clé cherchée sous la RLS du tenant qu'elle nomme ; liste et révocation filtrées par propriétaire (404 pour une autre) | `doitTaireLaCleDUneAutrePersonne`, `doitRefuserUneClePresenteeDansUnAutreTenant`, `CleExtractionContrat`, pentest 13 |
| API2 Authentification | Applicable | Secret de 256 bits, empreinte SHA-256 comparée à temps constant, échéance ≤ 90 jours, révocation immédiate (mise à jour conditionnelle), tenant inscrit et actif, refus sans motif, clé jamais lue dans l'adresse | `DecodeurCleExtractionTest`, `doitRefuserUneCle…` (révoquée, falsifiée, illisible, échue, autre tenant, tenant suspendu), pentest 13 |
| API3 Propriétés | Applicable | DTO explicites ; la clé n'est rendue qu'à l'émission ; `toString()` masqués | `doitListerLesClesDeLaPersonneSansSecret`, `ValeursExtractionTest`, `CleExtractionMappeurTest` |
| API4 Ressources | Applicable | 10 clés actives au plus par personne ; flux borné (1 000 cas, période ≤ 1 an) ; liste paginée ; libellé ≤ 80 | `doitPlafonnerLesClesActivesDUnePersonne`, `doitBornerLaDureeDeValiditeA90Jours`, `AnalytiqueControllerTest` |
| API5 Autorisation par fonction | Applicable | Clé limitée à `GET` sur les flux et à `analytique.lire` ; coupée sans `extraction.utiliser` ou module désactivé ; une clé n'émet pas de clé ; `denyAll` par défaut | `doitFermerALaCle…`, `doitInterdireAUneCle…`, `doitCouperLaCle…`, `doitCouperLesClesQuandLeTenantDesactive…`, `ConvertisseurJetonTest` |
| API6 Flux sensibles | Applicable | Flux jamais nominatif (pseudonyme par extraction) ; chaque lecture servie consignée au SIEM avec la clé et la route | `doitConsignerAuSiemChaqueLectureServie…`, `doitNePasConsignerDeLecture…` |
| API8 Configuration | Applicable | `no-store` à l'émission ; erreurs RFC 9457 sans détail ; aucune trace de pile | `doitRemettreLaCleUneFoisSansMiseEnCache`, pentest 13 (`FUITES`) |
| API9 Inventaire | Applicable | 5 opérations dans l'OpenAPI, la matrice d'accès du pentest et le tableau des SLO | `ContratApiDocumentationTest`, `pentest/donnees/matrice-acces.json` |
| Données sensibles (A02) | Applicable | Seule l'empreinte est stockée ; la clé n'apparaît ni dans une URL, ni dans un journal, ni dans le cache du client (mutation `gcTime: 0`, `reset()` à la fermeture) | `ValeursExtractionTest`, `PageClesExtraction.test.tsx`, `requetePowerQuery.test.ts` |
| Injection (A03) | Applicable | JPQL paramétré ; forme de la clé validée par expression bornée avant toute lecture | `ValeursExtractionTest` (`JetonCleExtraction`), `doitRefuserUneCleIllisible` |
| API7 SSRF, API10 API tierces | Non applicable | Aucun appel sortant : Excel et Power BI sont des clients | — |

## Statut
Réalisée le 5 décembre 2026 sur `feature/st45-extraction-excel`. Revue `gardien-architecture` : **non conforme** (B-1 révocation annulable
par une lecture concurrente, B-2 clés non coupées au retrait de la permission ou du module), corrigée le même jour (R-4, CA-3, CA-5,
CA-8, scénarios de sécurité, tests AAA, grille ci-dessus, plan JMeter).
- Tests ciblés verts après correction : `ExtractionControllerTest` (28), `GestionnairesExtractionTest`, `CleExtractionContrat` × 2,
  `ConvertisseurJetonTest`, `PorteeExtractionTest`, `DecodeurCleExtractionTest`, `AnalytiqueControllerTest`, `ConfigurationJeton*Test`,
  `ArchitectureTest`, `ResidenceTest`, `ConventionsTestsTest`, `ContratApiDocumentationTest` ; client `npm run verifier` vert.
- Couverture : 100 % des lignes et des branches sur chaque classe des modules `extraction` et des classes touchées de `commun`.
- **Non exécutés** : E2E `st45-extraction` et `ecrans`, pentest `13-cles-extraction`, tir JMeter `st45`, suite E2E complète, PIT, Stryker.

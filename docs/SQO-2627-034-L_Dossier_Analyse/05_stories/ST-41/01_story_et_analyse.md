# ST-41 — Bandeau d'arrêt planifié

| Épopée | Modules | Exigences |
|---|---|---|
| Exploitation du service | `locataire` (console plateforme et lecture du tenant), client `locataire` (console, bandeau) | B.13 ; addenda 03, gabarit SQ-EXI02 X-7.6 |


> **Addenda 05** (11 décembre 2026) : le gabarit SQ-EXI02 ne s'applique plus. La story reste livrée au titre de B.13 (exploitation, communication des arrêts) ;
> les références à SQ-EXI02 ci-dessous sont historiques. Voir [09_analyse_addenda_05.md](../../reponses/09_analyse_addenda_05.md).
## Récit
En tant qu'opératrice de la plateforme, je veux publier depuis la console un **avis d'arrêt planifié** (début, fin, message en
français et en anglais) visant tous les tenants ou certains d'entre eux, afin que chaque utilisateur des tenants visés voie un
**bandeau** dans l'application au moins 24 heures avant l'arrêt et jusqu'à sa fin.

## Validation au regard du besoin
- **X-7.6 (addenda 03, SQ-EXI02)** : arrêts planifiés hors 8 h-17 h ; arrêts non planifiés annoncés 7 jours avant ; **bandeau sur
  le site au moins 24 h avant tout arrêt**. Aujourd'hui, aucun bandeau ([analyse](../../reponses/06_analyse_addenda_03.md)).
- Le bandeau est publié par l'**éditeur** (portée `plateforme`, ADR 0011), jamais par un tenant : l'arrêt touche l'infrastructure
  commune. Il est lu par **chaque session de tenant**, quelles que soient ses permissions (aucune donnée de santé, aucun rôle exigé).
- Le préavis de 24 h est **contractuel** (X-7.6), pas une préférence du tenant : c'est une règle de la plateforme, codée dans le
  domaine (ADR 0005 ne s'applique qu'aux références fonctionnelles du tenant).

## Conception
- Agrégat `AvisArret` (module `locataire`, données de l'éditeur, ADR 0020) : période (`PeriodeArret`), message bilingue
  (`MessageAvis`), cible (`CibleAvis` : tous les tenants, ou une liste de tenants inscrits), date de publication, date de retrait.
- Tables `plateforme.avis_arret` et `plateforme.avis_arret_cible` (changeset `locataire:009`, SQL portable hors politiques RLS) ; écriture
  en portée plateforme seulement. Lecture du tenant **par la RLS** (même principe que `plateforme.offre`) : une cible n'est visible que
  du tenant qu'elle désigne (`locataire_vise IN (SELECT locataire_id FROM locataire.locataire)`, registre que la RLS restreint à la
  ligne du tenant), un avis que si le tenant est visé ou que l'avis vise tous les tenants. Aucune colonne `locataire_id` dans le
  schéma `plateforme` (`InspectionCatalogueTest`).
- Persistance Spring Data JPA (ADR 0009, ADR 0039) : `AvisArretJpa`, `AvisArretDepot`, requêtes JPQL portables.
- API : console `GET|POST /api/v1/plateforme/arrets`, `POST /api/v1/plateforme/arrets/{id}/retrait` (permissions
  `plateforme.arrets.lire`, `plateforme.arrets.administrer`) ; tenant `GET /api/v1/arrets-planifies` (toute session de tenant ; un
  jeton de portée plateforme y est refusé, 403).
- Client : page `/plateforme/arrets` (UI-78, publication en modale `<dialog>`, retrait confirmé) et bandeau `BandeauArret` sous
  l'en-tête de chaque écran d'une session de tenant (UI-79), dans le flux (aucun élément fixe), message dans la langue de l'interface.

## Règles vérifiables
| ID | Règle | Test |
|---|---|---|
| R-1 | Un avis est publié **au moins 24 h avant le début** de l'arrêt ; sinon refus 422 `locataire.arret.preavis-insuffisant`. Exactement 24 h est accepté. | `ArretsDomaineTest.doitRefuserUnPreavisDeMoinsDe24Heures`, `doitAccepterUnPreavisDeExactement24Heures` ; `ArretsApplicationTest.doitRefuserLaPublicationMoinsDe24HeuresAvantLeDebut` ; `ArretPlanifieControllerTest.doitRefuserUnPreavisInsuffisantAvecUnCodeStable` |
| R-2 | La fin est **postérieure** au début (400 `locataire.arret.fin-avant-debut` sur le champ `fin`) ; début et fin obligatoires (`locataire.arret.date-obligatoire`). | `ArretsDomaineTest.doitRefuserUneFinQuiNePrecedePasLeDebut`, `doitExigerLeDebutEtLaFin` ; `ArretsApplicationTest.doitRapporterToutesLesErreursDeSaisieEnUneFois` |
| R-3 | Le message est saisi **en français et en anglais** (1 à 500 caractères chacun, `locataire.arret.message-invalide`). | `ArretsDomaineTest.doitExigerLeMessageDansLesDeuxLangues` |
| R-4 | L'avis vise **tous les tenants** ou **au moins un tenant inscrit** (`locataire.arret.cible-vide`, `locataire.arret.locataire-inconnu`, au plus 100). | `ArretsDomaineTest.doitExigerAuMoinsUnTenantVise`, `doitBornerLeNombreDeTenantsVises` ; `ArretsApplicationTest.doitRefuserUnTenantVisePasInscrit` |
| R-5 | Chaque utilisateur d'un tenant visé voit l'avis **de sa publication jusqu'à la fin** de l'arrêt ; un tenant non visé ne le voit pas (RLS et filtre). | `ArretsDomaineTest.doitEtreEnVigueurDeLaPublicationJusquALaFin` ; `AvisArretContrat` (doublure et PostgreSQL) ; `ArretPlanifieControllerTest.doitMontrerLeBandeauAuxSeulsTenantsVises` ; `BandeauArret.test.tsx` |
| R-6 | L'avis se **retire** ; il disparaît alors du bandeau ; un second retrait est refusé (409 `locataire.arret.deja-retire`), un avis inconnu donne 404. | `ArretsDomaineTest.doitRefuserUnSecondRetrait` ; `ArretsApplicationTest.doitRetirerUnAvisQuiDisparaitDuBandeau`, `doitSignalerUnAvisIntrouvable` ; `ArretPlanifieControllerTest.doitRetirerLAvisPuisRefuserUnSecondRetrait` |
| R-7 | Refus par défaut : la console exige `plateforme.arrets.*` (jeton de tenant → 403) ; le bandeau exige une session de tenant (jeton plateforme → 403). | `ArretPlanifieControllerTest.doitRefuserLaConsoleAUnJetonDeTenant`, `doitRefuserLeBandeauAUnJetonDePlateforme` |
| R-8 | Interface : bandeau et page conformes WCAG 2.2 AA (axe-core à 0), message dans la langue de l'interface, aucune superposition aux 4 largeurs. | `BandeauArret.test.tsx`, `PageArrets.test.tsx` ; E2E `st41-bandeau-arret.spec.ts` (bandeau du tenant, console) |

## Hors périmètre
- **Plage hors 8 h-17 h** et préavis de **7 jours** des arrêts non planifiés : engagements d'exploitation de l'éditeur (plan de soutien
  de l'offre), non vérifiés par le logiciel ; la console affiche seulement le rappel de la règle.
- Notification courriel des utilisateurs (le bandeau suffit à X-7.6) ; page d'état publique hors session.
- Modification d'un avis publié : on le retire et on en publie un nouveau (le préavis de 24 h s'applique de nouveau).

## Statut
Réalisée le 4 décembre 2026 sur `feature/st41-bandeau-arret` ; OpenAPI régénérée. Non exécutés (poste partagé) : `mvn verify` complet, `st41-bandeau-arret.spec.ts` et la suite E2E, PIT, Stryker, JMeter (lignes SLO « à mesurer »). `/plateforme/arrets` n'entre pas dans `ecrans.json`, qui ne liste que les écrans d'une session de tenant ; l'E2E ST-41 contrôle la console (axe-core, débordement).

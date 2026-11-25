# ST-22 — Décès du patient et rapport de mortalité liée aux infections

| Épopée | Modules | Exigences |
|---|---|---|
| Rapports et indicateurs | `mortalite` (nouveau), `surveillance` (port des cas), `alerte` (port du statut de porteur), client (`mortalite`) | A.4.6 (souhaitable), A.4.8 (souhaitable) |

## Récit
En tant que conseillère ou gestionnaire en PCI, je veux déclarer le décès d'un patient (date, installation, cause, imputabilité) et
obtenir un rapport de mortalité filtrable par installation qui montre, pour chaque décès, la cause, le statut de porteur et le
diagnostic infectieux, afin de suivre la mortalité liée aux infections nosocomiales.

## Validation au regard du besoin
- **A.4.6** : « interroger les données de mortalité liée aux infections nosocomiales pour toutes les installations déployées ». Le
  rapport compte les décès **associés** à une infection nosocomiale (cas nosocomial dans les 30 jours précédents) et les décès
  déclarés **attribuables**.
- **A.4.8** : « rapport sur la mortalité incluant la raison du décès, le statut de porteur et le diagnostic, avec possibilité de
  filtrer par installation ». Chaque ligne porte la cause, les portages actifs au jour du décès et les cas du patient.
- Avant ST-22, le décès n'était saisissable que comme événement de formulaire (ST-19), sans lien avec le portage ni les cas.

## Hypothèses (à confirmer : Q-74, Q-13)
| ID | Hypothèse |
|---|---|
| H-1 | Le décès est **saisi** dans la fiche du patient. L'alimentation par l'ADT (A03, PID-29 date et PID-30 indicateur de décès) viendra avec la réponse à Q-74, sans changer le modèle (provenance « interface »). |
| H-2 | Un patient a **au plus un décès actif** ; une erreur se corrige par le retrait de la déclaration, conservée pour la traçabilité. |
| H-3 | L'**imputabilité** suit la revue de mortalité usuelle en PCI : attribuable, contributive, non liée, indéterminée (valeur obligatoire, « indéterminée » par défaut à l'écran). |
| H-4 | La **cause** est un texte borné (250 caractères) : aucune nomenclature (CIM-10) n'est confirmée. |
| H-5 | Le **diagnostic** est l'ensemble des cas de surveillance du patient débutés dans les **30 jours** précédant le décès (bornes incluses), quel que soit leur état dans le workflow ; le décès est **associé** à une infection nosocomiale si l'un d'eux est d'acquisition nosocomiale (ST-17). |
| H-6 | Le **statut de porteur** est l'ensemble des portages actifs le jour du décès (ST-05). |
| H-7 | L'**installation** est celle du décès ; elle porte la portée de l'utilisateur et le filtre du rapport. |

## Règles vérifiables
1. Déclaration : patient du tenant (404), installation requise et dans la portée, date requise et non future, cause requise
   (≤ 250 caractères), imputabilité connue ; toutes les erreurs de champ ensemble ; un second décès actif est refusé (409).
2. Retrait : décès du patient dans la portée (sinon 404) ; un décès déjà retiré est refusé (422).
3. Rapport : période requise, début ≤ fin, au plus 366 jours ; installation facultative, limitée à la portée ; au plus 5 000 décès
   par demande (sinon refus explicite) ; lignes paginées, les plus récentes d'abord.
4. Totaux : décès, décès associés à une infection nosocomiale (H-5), décès attribuables (H-3) ; ils portent sur toute la période,
   pas seulement sur la page.
5. Permissions : `mortalite.lire` (fiche et rapport), `mortalite.declarer` (déclaration et retrait) ; tenant du jeton (RLS).
6. Aucun nom de patient dans le rapport : la ligne mène à la fiche, où l'accès est contrôlé.

## Critères d'acceptation
| ID | Critère |
|---|---|
| CA-1 | **Étant donné** un patient sans décès, **lorsque** le décès est déclaré (installation, date, cause, imputabilité), **alors** la fiche l'affiche et un second décès est refusé. |
| CA-2 | **Étant donné** un patient décédé le 20 octobre avec un cas nosocomial débuté le 5 octobre et un portage actif, **lorsque** le rapport d'octobre est demandé, **alors** la ligne montre la cause, le portage et le cas, et le décès compte parmi les associés. |
| CA-3 | **Étant donné** un cas débuté 31 jours avant le décès, **alors** il n'est pas un diagnostic du décès et le décès n'est pas associé. |
| CA-4 | **Étant donné** des décès dans deux installations, **lorsque** le rapport est filtré sur l'une, **alors** seuls ses décès sont comptés. |
| CA-5 | **Étant donné** une période inversée, **alors** le rapport est refusé sur le champ `fin`. |
| CA-6 | **Étant donné** un décès déclaré par erreur, **lorsqu'**il est retiré, **alors** il disparaît de la fiche et du rapport, et un nouveau décès peut être déclaré. |

## Conception
- Module `mortalite` (ADR 0034) : agrégat `Deces`, port `DecesRepository` (Spring Data JPA, ADR 0009), lecture `RegistreDeces`
  (JdbcClient), service de domaine `LienInfection` (fenêtre de 30 jours).
- Ports publiés consommés : `DiagnosticsPatients.cas` (surveillance) et `StatutPorteur` (alerte) ; vues neutres (UUID, dates,
  texte), aucune table d'un autre module lue.
- API : `GET|POST /api/v1/patients/{patient}/deces`, `POST /api/v1/patients/{patient}/deces/{deces}/retrait`,
  `GET /api/v1/mortalite/rapport`.
- Client : section « Décès » de la fiche patient (modale `<dialog>` de déclaration, confirmation du retrait) et écran
  « Rapport de mortalité » (UI-71).

## Tests
- Unitaires : `Deces`, `Cause`, `LienInfection`, gestionnaires (déclaration, retrait, lecture, rapport).
- Contrat de port : `StatutPorteur` (doublure et adaptateur PostgreSQL), `DecesRepository` (doublure et JPA), `DiagnosticsPatients` (doublure et JdbcClient).
- Intégration : contrôleurs (permissions, 404 d'un autre tenant, RFC 9457).
- BDD : `02-indicateurs.md` (rapport de mortalité, fenêtre de 30 jours).
- E2E : `st22-mortalite` (déclaration dans la fiche, rapport filtré) ; `ecrans.spec.ts` (« Rapport de mortalité »).

## Reste après réponse du client
- Q-74 : alimentation par l'ADT, distinction attribuable / toutes causes à confirmer, nomenclature de la cause.
- Q-13 : date de décès comme donnée démographique du patient (déclaration SI-SPIN).

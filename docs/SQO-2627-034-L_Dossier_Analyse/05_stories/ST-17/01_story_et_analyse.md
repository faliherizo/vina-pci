# ST-17 — Recherche avancée et recherche de contacts

| Épopée | Modules | Exigences |
|---|---|---|
| Surveillance, alertes | `parcours`, `alerte`, `surveillance` | A.2.1, A.1.1, critère 3 (éliminatoire), critère 5 (contacts étroits) |

## Récit
En tant que conseillère PCI, je veux retrouver en quelques étapes les patients ayant partagé une unité avec un cas, avec la durée de
leur exposition, les mettre sous suivi pour être alertée à leur retour, et distinguer dans le registre les cas nosocomiaux des cas
communautaires, afin d'agir vite sur une transmission ou une éclosion.

## Validation au regard du besoin
- **A.2.1** (obligatoire) : recensement des contacts, temps d'exposition, croisement des données, **alertes personnalisables au retour
  d'un cas contact**. **Critère 3** (15 %, éliminatoire) : distinguer nosocomial et communautaire (date d'admission, durée de séjour),
  identifier les contacts intrahospitaliers, produire rapidement une liste de cas et de contacts. **Critère 5** : contacts étroits.
- Réutilisation : le parcours (ST-01, ST-04) donne les présences par unité ; le **portage** (ST-05) porte déjà l'alerte à l'admission.
  Un contact suivi est un portage dont l'agent est une valeur du catalogue désigné (ex. « Contact SARM ») : alertes personnalisables
  par le tenant, sans liste figée (ADR 0025).

## Règles vérifiables
1. **Co-présence** : pour un patient index et une période, chaque autre patient présent dans une **même unité** pendant un intervalle
   chevauchant une présence de l'index ; intervalle de chevauchement et durée. Les mouvements annulés sont ignorés ; une présence en
   cours court jusqu'à la fin de la période. Au plus 200 lignes.
2. **Contacts** : co-présences regroupées par patient (expositions, durée totale), filtrées par durée minimale (minutes, facultative),
   triées par durée décroissante ; un contact déjà sous suivi actif est signalé.
3. **Mise sous suivi** : pour les contacts choisis, un portage par patient avec l'agent choisi (valeur du catalogue désigné, en vigueur)
   et une date de début ; un contact déjà suivi pour cet agent n'est pas dupliqué. L'alerte au retour suit ST-05.
4. **Acquisition** d'un cas : le tenant fixe un **seuil** en heures (paramètres de surveillance, aucune valeur par défaut). À la
   création du cas, l'acquisition est **nosocomiale** si le début survient au moins seuil heures après l'admission du séjour en cours,
   **communautaire** sinon (ou sans séjour), **indéterminée** sans seuil. Le registre se filtre par acquisition.
5. Permissions : `alerte.lire` pour rechercher, `alerte.gerer` pour mettre sous suivi ; aucun nom ni identifiant de patient dans la
   liste (lien vers la fiche, comme le registre des cas).

## Critères d'acceptation
| ID | Critère |
|---|---|
| CA-1 | **Étant donné** un patient index et deux patients passés dans son unité pendant la période, **alors** ils sont listés avec leur durée d'exposition, le plus exposé d'abord. |
| CA-2 | **Étant donné** une durée minimale, **alors** les contacts plus brefs sont exclus. |
| CA-3 | **Étant donné** des contacts mis sous suivi « Contact SARM », **lorsque** l'un est réadmis, **alors** une alerte est émise (ST-05). |
| CA-4 | **Étant donné** un seuil de 48 h, **alors** un cas débutant 3 jours après l'admission est nosocomial, un cas sans séjour communautaire, et le registre filtre l'un ou l'autre. |
| CA-T | Les co-présences et contacts d'un tenant sont invisibles d'un autre. |

## Conception ([ADR 0025](../../../adr/0025-contacts-suivis-comme-portages.md))
- `parcours` : port publié `CoPresences` (requête SQL sur les mouvements effectifs, fenêtre `LEAD`).
- `alerte` : requête `RechercherContacts`, commande `MettreContactsSousSuivi` (déclarations de portage) ; API
  `GET /api/v1/alertes/contacts`, `POST /api/v1/alertes/contacts/suivis`.
- `surveillance` : `AcquisitionCas`, `PolitiqueAcquisition` ; seuil dans les paramètres ; colonne `acquisition` du cas ; filtre du
  registre (`GET /api/v1/surveillance/cas?acquisition=`).
- Client : page « Contacts du patient » (UI-60) depuis la fiche du patient ; colonne et filtre « Acquisition » du registre ; seuil dans
  les paramètres de surveillance.

## Tests
Unitaires (regroupement, durée, politique d'acquisition), contrat du port `CoPresences` (PostgreSQL), intégration API (contacts,
suivi, alerte au retour, filtre du registre, isolation), E2E `st17-contacts` (JSON), JMeter `st17`.

## Bilan ST-17 (19 novembre 2026)
- `parcours` : port publié `CoPresences` (CTE `LEAD` sur les mouvements effectifs, annulations ignorées, présence en cours prolongée
  jusqu'à la fin de la période, intervalles bornés, au plus 500 lignes) ; `RepertoireSejours.enCoursLe` (séjour en cours à un moment).
- `alerte` : `Exposition`, `Contact`, `RegroupementContacts` (cumul par patient, durée minimale, plus exposé d'abord) ;
  `RechercherContactsGestionnaire` (période ≤ 90 jours, contact déjà suivi signalé) ; `MettreContactsSousSuiviGestionnaire`
  (portage par contact via la déclaration de ST-05, sans doublon pour le même agent, 1 à 200 contacts) ;
  `GET /api/v1/alertes/contacts`, `POST /api/v1/alertes/contacts/suivis` (`alerte.lire` / `alerte.gerer`).
- `surveillance` : `AcquisitionCas`, `PolitiqueAcquisition`, seuil du tenant (1 à 720 h, journalisé comme configuration), acquisition
  calculée à la création (détection : séjour du résultat ; déclaration : séjour en cours) et conservée à la correction ; filtre
  `acquisition` du registre ; `GET|POST /api/v1/surveillance/parametres/acquisition` ; Liquibase `surveillance:005-acquisition`.
- Client : page « Contacts du patient » (UI-60, lien depuis le statut porteur), modale de mise sous suivi, colonne et filtre
  « Acquisition » du registre, section « Acquisition des cas » des définitions de surveillance ; fr-CA / en-CA.
- Correctif issu de l'E2E : les unités étaient libellées en lisant les unités de **toutes** les installations du tenant (234 requêtes
  sur la base de démonstration) ; chaque co-présence porte désormais l'installation de son séjour et seules les installations
  concernées sont lues.

| Porte | Résultat |
|---|---|
| Backend `verify` (avant le correctif N+1) | 2 483 tests, 0 échec ; couverture agrégée 99,97 % lignes, 97,92 % branches ; toutes les classes ST-17 à 100 % lignes ; ArchUnit, Checkstyle, AAA : 0 |
| Tests ciblés après le correctif | 54 tests (domaine, application, PostgreSQL, API, conventions) : 0 échec |
| Frontend `verifier` (après le correctif) | 707 tests ; 100 % lignes, 98,76 % branches ; seuils par fichier atteints |
| E2E `st17-contacts` (1280 px) | 2/2 (CA-1 à CA-4) |
| E2E `ecrans` (1280 px) | « Contacts du patient » conforme ; 27/32 — 5 écrans hors ST-17 en dépassement de délai axe-core sous une charge machine de 330 à 660 (tir d'un autre projet), à rejouer |
| E2E `st17-contacts` et `ecrans` (quatre largeurs, rejoués après ST-13 bis, charge normale) | 148/148 avec ST-13 bis — les 5 dépassements axe-core ne se reproduisent pas |
| Suite E2E complète, PIT, Stryker, JMeter `st17` | **Non exécutés** (cadence : nuit ou fin de semaine) |

Limites connues : la correction du début d'un cas ne recalcule pas l'acquisition (ADR 0025) ; CA-2 (durée minimale) est couvert par les
tests unitaires et d'API, pas par l'E2E.

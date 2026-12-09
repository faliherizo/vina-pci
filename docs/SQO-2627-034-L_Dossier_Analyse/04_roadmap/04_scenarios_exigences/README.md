# Scénarios par exigence du client — SQO-2627-034-L

> Inventaire **complet** des exigences de l'appel d'offres SQO-2627-034-L (seul appel d'offres du dépôt) et du scénario qui prouve
> chacune. Il remplace, en l'étendant, la [matrice E2E du 13 novembre](../03_scenarios_e2e_exigences.md) : toutes les grilles sont
> couvertes, et les exigences fonctionnelles sont automatisées en **BDD** (backend, Java) en plus de l'E2E (Playwright).

## Documents

| Document | Exigences | Nombre |
|---|---|---|
| [01 — Grille A, exigences fonctionnelles](01_grille_A_fonctionnelle.md) | critères A.1 à A.7 de l'annexe 7.00 | 51 |
| [02 — Grille B, exigences techniques et contractuelles](02_grille_B_technique.md) | critères B.1 à B.15 | 125 |
| [03 — EF et EFT](03_exigences_EF_EFT.md) | exigences fonctionnelles de travail et transverses multi-tenant | 35 |
| [04 — ENF](04_exigences_ENF.md) | exigences non fonctionnelles de travail | 31 |

Sources : [grille de conformité](../../00_sources/07_criteres_de_conformite.md), [devis](../../00_sources/01_devis_technique.md),
[EF/EFT](../../02_exigences/01_exigences_fonctionnelles.md), [ENF](../../02_exigences/02_exigences_non_fonctionnelles.md),
[réponses proposées à la grille](../../reponses/04_reponses_proposees_conformite.md).

## Modes de vérification

| Mode | Où | Ce qu'il prouve |
|---|---|---|
| **BDD** | `backend/src/bdd/scenarios/*.md` (Gherkin en Markdown, exécuté par Cucumber-JVM) | La règle métier de bout en bout sur l'API réelle et PostgreSQL réel, rédigée dans la langue du client. |
| **E2E** | `e2e/tests/*.spec.ts`, données `e2e/donnees/*.json` | Le parcours à l'écran, aux quatre largeurs, avec axe-core et contrôles de mise en page. |
| **INT** | `backend/src/test/java` (intégration, contrats de ports, ArchUnit) | Une règle technique (RLS, chiffrement, journalisation, architecture). |
| **PERF** | `perf/plans/*.jmx` | Les budgets de temps de réponse (SLO). |
| 📄 | documentation livrée (guides, procédures, ADR, SLA) | Un livrable documentaire. |
| 🤝 | engagement de l'entreprise | Une obligation contractuelle ou organisationnelle, validée par la direction. |

## Statuts

✅ automatisé et vert · ⏳ scénario rédigé, automatisation en cours · ◐ partiel (l'écart est nommé) · ⛔ bloqué par une question au
client (Q-xx) · 📄 vérifié par un livrable ou un engagement.

## Exécution

```bash
cd backend && ./mvnw test -Dtest=ScenariosBddTest        # scénarios BDD seuls (rapport : target/bdd/rapport.html)
cd backend && ./mvnw verify                              # toutes les portes, BDD compris
PCI_BASE=pci_e2e docker compose --profile e2e run --rm e2e tests/<spécification>.spec.ts   # E2E ciblé
```

Les scénarios BDD s'exécutent à chaque construction ; la suite E2E complète suit la cadence du dépôt (fin de semaine ou nuit).
Fonctionnement des scénarios BDD : [`backend/src/bdd/README.md`](../../../../backend/src/bdd/README.md).

## Complément du 26 novembre 2026 — refus et cas limites par exigence

Les cas d'essai E2E de chaque exigence fonctionnelle (nominal, limites, refus) sont listés dans la
[matrice E2E](../03_scenarios_e2e_exigences.md). Cinq spécifications nouvelles (`ef023-patient-refus`, `ef001-surveillance-refus`,
`ef004-parcours-refus`, `ef008-rapports-refus`, `ef012-referentiels-refus`, [scénarios](../../../../e2e/scenarios/refus-par-exigence.md))
ajoutent 81 cas : validation par champ (400), refus de droit (403), donnée de l'organisation voisine ou inexistante (404), unicité (409),
limites de date, de période et de pagination, et quatre états d'erreur à l'écran contrôlés par axe-core. **81 tests verts** à 1 280 px
contre la pile conteneurisée (états d'erreur aussi verts à 390 px) ; suite complète à la cadence de nuit. Deux écarts applicatifs
consignés puis corrigés le même jour : D-01 (modale de démasquage, message du champ absent) et D-02 (paramètre `installationId` manquant non nommé).

## Complément du 22 novembre 2026 — E2E par exigence

Deux fonctionnalités d'écran manquaient encore et sont livrées : la **recherche d'un patient par la valeur exacte d'un identifiant**
dans l'écran UI-31 (EF-025 ; valeur gardée hors de l'URL et du cache, ADR 0006) et la **comparaison de deux courbes** dans l'écran
Rapports et analyses (A.7.4 ; programme comparé facultatif, tableau « Comparaison des courbes »). Les exigences qui n'étaient prouvées
qu'en BDD ont reçu leurs scénarios E2E, rédigés dans [`e2e/scenarios/`](../../../../e2e/scenarios/README.md) avec leurs données JSON :
EF-025, EF-017, A.1.2.4 à A.1.2.9 (dont le résultat textuel COVID-19), A.1.6, A.5.1, A.6.2, A.1.5, A.4.5, A.4.10, A.7.2, A.7.3,
A.7.4, A.7.7. Exécution ciblée : **160 tests verts aux quatre largeurs** (sept nouvelles spécifications, spécifications touchées et
contrôles d'écran des deux écrans modifiés ; 7 dépassements de délai dus à la charge du poste, rejoués verts avec 2 workers) ;
nouvelles spécifications vertes aussi sur une base E2E neuve. La suite E2E complète suit
la cadence de nuit.

## Bilan au 20 novembre 2026

| Document | ✅ automatisé | ◐ partiel | ⛔ bloqué | 📄 livrable / engagement |
|---|---:|---:|---:|---:|
| Grille A (51 critères, 51 lignes) | 35 | 13 | 1 | 2 |
| Grille B (125 critères, 90 lignes ; certaines regroupent des critères de même nature) | 45 | 15 | 0 | 30 |
| EF / EFT (35) | 31 | 4 | 0 | 0 |
| ENF (31) | 19 | 3 | 0 | 9 |

**Mise à jour du 8 décembre 2026, grille A.** Chacun des 49 critères de la section A de l'annexe est prouvé par au moins une
spécification E2E qui le cite, ce que vérifie `a00-exigences-fonctionnelles.spec.ts` contre la matrice
`e2e/donnees/exigences-fonctionnelles.json`. Les derniers ajouts couvrent A.3.1, A.3.4, A.4.1, A.4.4, A.4.9, A.5.2 et A.5.3
([scénarios](../../../../e2e/scenarios/exigences-a-completes.md)).

**Exécution.** BDD : 8 fonctionnalités, **105 scénarios et 521 étapes verts** dans `./mvnw verify` (avec 2 935 tests JUnit,
couverture 99,93 % des lignes et 97,35 % des branches). E2E : spécifications existantes et nouvelle `eft006-multi-tenant`
(8 sur 8 aux quatre largeurs) ; la suite E2E complète suit la cadence du dépôt.

**Écarts restants (◐, ⛔), tous nommés dans les tableaux.**
- Réponses du client attendues : Q-04 (flux GIC, Renal insight, eClinibase, ERDV, Radimage ; synchronisation porteurs vers
  l'admission), Q-05 (volumes du chargement historique), Q-07 (format SI-SPIN, nomenclature SPIN officielle), Q-13 (champs
  patient : sexe, âge, décès pour les rapports de mortalité), Q-51 (transport et accusé ESV2).
- Développés le 21 novembre 2026 : taux de réadmission à 30 jours (A.4.11, ST-18, écran UI-68) et rapport des complications
  DACD et autres événements cliniques (A.4.12, A.1.2.7, ST-19, écran UI-69) ; scénarios BDD ajoutés à `04-parcours-patients` et
  `02-indicateurs`.
- Hors application : critères d'exploitation (hébergement, SLA, formation, soutien, rustines) prouvés par leurs livrables.

# Scénarios E2E ajoutés par exigence du client (22 novembre 2026)

Scénarios de bout en bout écrits pour les exigences fonctionnelles de l'appel d'offres SQO-2627-034-L qui n'étaient prouvées qu'en
BDD ou en intégration, ou dont l'écran manquait. Chaque fichier rédige ses scénarios en « Étant donné · Lorsque · Alors », nomme la
spécification Playwright qui les exécute (`e2e/tests/`) et son jeu de données JSON (`e2e/donnees/`, validé au chargement par
`e2e/src/donnees.ts`). L'inventaire complet des exigences reste [04_scenarios_exigences](../../docs/SQO-2627-034-L_Dossier_Analyse/04_roadmap/04_scenarios_exigences/README.md).

Chaque scénario s'exécute aux quatre largeurs (390, 768, 1280, 1680 px), avec contrôle axe-core et contrôle de mise en page
(`verifierConformite`) à chaque écran traversé.

| Fichier | Exigences | Spécification · données |
|---|---|---|
| [ef025-recherche-identifiant.md](ef025-recherche-identifiant.md) | EF-025, EF-020 | `ef025-recherche-identifiant` · `ef025-recherche-identifiant.json` |
| [ef017-portee-installation.md](ef017-portee-installation.md) | EF-017, EF-014, A.4.5 | `ef017-portee-installation` · `ef017-portee-installation.json` |
| [a51-surveillance-programmes.md](a51-surveillance-programmes.md) | A.1.2.4, A.1.2.5, A.1.2.6, A.1.2.8, A.1.2.9, A.1.6, A.5.1, A.6.2 ; EF-002, EF-019 | `a51-surveillance-programmes` · `a51-surveillance-programmes.json` |
| [a74-comparaison-courbes.md](a74-comparaison-courbes.md) | A.7.3, A.7.4, A.1.7.2 ; EF-008 | `a74-comparaison-courbes` · `a74-comparaison-courbes.json` |
| [a15-ventilation-specialite.md](a15-ventilation-specialite.md) | A.1.5, A.4.5, A.7.5 ; EF-007 | `a15-ventilation-specialite` · `a15-ventilation-specialite.json` |
| [a410-sejours-duree.md](a410-sejours-duree.md) | A.4.10, A.7.1, A.7.2 | `a410-sejours-duree` · `a410-sejours-duree.json` |
| [a77-nouvel-agent.md](a77-nouvel-agent.md) | A.7.7, A.4.2 ; EF-006 | `a77-nouvel-agent` · `a77-nouvel-agent.json` |
| [st20-sejours-profil.md](st20-sejours-profil.md) | A.7.2 (ST-20, 24 novembre 2026) | `st20-sejours-profil` · `st20-sejours-profil.json` |
| [st21-interventions.md](st21-interventions.md) | A.1.7.3, A.4.7, A.1.3 (ST-21, 24 novembre 2026) | `st21-interventions` · `st21-interventions.json` |
| [st22-mortalite.md](st22-mortalite.md) | A.4.6, A.4.8 (ST-22, 24 novembre 2026) | `st22-mortalite` · `st22-mortalite.json` |
| [st23-alerte-complication.md](st23-alerte-complication.md) | A.4.12 (ST-23, 24 novembre 2026) | `st23-alerte-complication` · `st23-alerte-complication.json` |
| [refus-par-exigence.md](refus-par-exigence.md) | refus et cas limites de EF-001 à EF-027 (26 novembre 2026) | `ef023-patient-refus`, `ef001-surveillance-refus`, `ef004-parcours-refus`, `ef008-rapports-refus`, `ef012-referentiels-refus` · JSON homonymes |
| [exigences-st62.md](exigences-st62.md) | EF-003, EF-006, EF-007, EF-008, EF-012, EF-019, EF-027, EFT-004, A.3.5, A.4.3, A.4.7 (ST-62, 8 décembre 2026) | `ef003-actes`, `ef012-flux-consolide`, `ef027-activation`, `ef019-regles`, `ef007-pathogene`, `ef006-statut-porteur` · JSON homonymes |
| [exigences-a-completes.md](exigences-a-completes.md) | A.3.1, A.3.4, A.4.1, A.4.4, A.4.9, A.5.2, A.5.3 ; matrice de toute la section A (8 décembre 2026) | `a41-organismes-resistants`, `a52-revision-definition`, `a31-nomenclature-spin`, `a00-exigences-fonctionnelles` · JSON homonymes et `exigences-fonctionnelles.json` |
| [exigences-catalogue.md](exigences-catalogue.md) | EFT-007 ; matrice des 35 exigences du catalogue EF/EFT (9 décembre 2026) | `eft007-contexte-tenant`, `a00-exigences-fonctionnelles` · `eft007-contexte-tenant.json` et `exigences-catalogue.json` |

## Fiches de cas de tests par critère (17 décembre 2026)

Chaque critère de la section A (51) a sa fiche dans [`e2e/cas-de-tests/`](../cas-de-tests/README.md) : fonctionnalités vérifiées,
puis chaque cas de tests (90) avec son scénario « Étant donné · Lorsque · Alors », sa spécification, le titre exact du test
Playwright, ses jeux de données JSON et la commande qui l'exécute. Source unique : `e2e/donnees/cas-de-tests-a.json` ; fiches
régénérées par `cd e2e && npm run cas-de-tests` ; `a00-exigences-fonctionnelles` échoue si une fiche manque, n'est plus à jour ou
cite un test qui n'existe pas.

## Exécution

```bash
cd e2e && npx playwright test tests/ef025-recherche-identifiant.spec.ts --project=largeur-1280   # une spécification, une largeur
cd e2e && npx playwright test tests/ef025-recherche-identifiant.spec.ts tests/ef017-portee-installation.spec.ts \
  tests/a51-surveillance-programmes.spec.ts tests/a74-comparaison-courbes.spec.ts tests/a15-ventilation-specialite.spec.ts \
  tests/a410-sejours-duree.spec.ts tests/a77-nouvel-agent.spec.ts                               # les nouvelles, 4 largeurs
```

Par exigence de l'annexe 7.00 (section A) ou du catalogue EF/EFT : `outils/tests.sh e2e:exigences` (toutes) ou
`outils/tests.sh e2e:exigences A.4.1 EF-022 EFT-007 -- tout`.

## Restent hors E2E

Au 8 décembre 2026, après ST-62 : ESV2 (Q-51) et Radimage (Q-60). Ont désormais leurs scénarios E2E :
- GIC et Renal insight (ST-46), et le renvoi vers l'admission (ST-28) : [exigences-st62.md](exigences-st62.md) ;
- eRDV : `st51-rendez-vous-attendus` ;
- chargement historique : `st47` à `st50` ;
- SI-SPIN par simulateur : `st44-simulateurs` ;
- sexe et décès : `st13bis-sexe`, `st22-mortalite`.

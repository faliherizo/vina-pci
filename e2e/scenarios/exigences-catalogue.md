# Catalogue de travail EF / EFT — matrice exécutable et scénarios ajoutés (9 décembre 2026)

**Démarche.** Chaque exigence du [catalogue de travail](../../docs/SQO-2627-034-L_Dossier_Analyse/02_exigences/01_exigences_fonctionnelles.md)
(EF-001 à EF-027, EFT-001 à EFT-008, soit 35 exigences) a été rapprochée des spécifications Playwright. Toutes étaient livrées par
une story. Mais dix d'entre elles n'étaient citées par aucune spécification, même quand une spécification les prouvait déjà :
EF-010, EF-011, EF-013, EF-015, EF-022, EF-024, EFT-002, EFT-003, EFT-005 et EFT-007.

- Neuf de ces exigences étaient déjà prouvées par une spécification existante. Celle-ci les cite désormais en tête de fichier.
- EFT-007 n'avait de preuve qu'en intégration. Elle reçoit la spécification ci-dessous.

| Exigence | Avant | Spécification · données |
|---|---|---|
| EFT-007 | Intégration seulement : `IntegrationControllerTest`, `ReceptionMllpIntegrationTest`, `LotMigrationControllerTest`, `RepriseControllerTest`, `ExtractionControllerTest`, `ArchiveTenantZipAdaptateurTest`, `AvisControllerTest` (« autre tenant ») | `eft007-contexte-tenant` · `eft007-contexte-tenant.json` |

**Matrice.** [`e2e/donnees/exigences-catalogue.json`](../donnees/exigences-catalogue.json) relie chacune des 35 exigences à ses
spécifications. Une exigence dont la conformité attend une réponse du client porte aussi sa **réserve** : EF-010 (Q-07), EF-011,
EF-012 (Q-04, Q-60) et EF-013 (Q-05).

Le second test de `a00-exigences-fonctionnelles.spec.ts` la contrôle à chaque tir, comme la matrice de l'annexe A :
- chaque exigence du document y figure ;
- chaque spécification nommée existe et cite l'identifiant.

Exécution par exigence : `outils/tests.sh e2e:exigences EFT-007 EF-022`.

## EFT-007 — contexte du tenant préservé par les connecteurs

```gherkin
Fonctionnalité: Un connecteur ne sert que son tenant

  Contexte:
    Étant donné le tenant de démonstration et l'organisation voisine, servis par le même sujet (EFT-006)
    Et un connecteur « E2E-EFT7-… » du tenant de démonstration, sur l'installation E2E-EFT007

  Scénario: Un message adressé au connecteur d'un autre tenant est refusé sans rien enregistrer
    Lorsque l'organisation voisine dépose un ADT^A01 au code de ce connecteur
    Alors la réponse est 404 « integration.connecteur.introuvable »
    Et aucun séjour n'existe pour ce dossier, ni dans un tenant ni dans l'autre

  Scénario: L'écran Intégration de l'organisation voisine ne montre pas le connecteur
    Étant donné une session de l'organisation voisine
    Lorsqu'elle ouvre l'écran Intégration
    Alors le connecteur de la démonstration n'y figure pas
    Et l'écran est conforme (axe-core, mise en page, collisions)
```

Spécification : `e2e/tests/eft007-contexte-tenant.spec.ts`, aux quatre largeurs (390, 768, 1280, 1680 px). Données :
`e2e/donnees/eft007-contexte-tenant.json`, validées au chargement par `e2e/src/donnees.ts`.

# ST-62 — Couverture E2E de toutes les exigences fonctionnelles

| Épopée | Modules | Exigences |
|---|---|---|
| Qualité, preuve de conformité | E2E (`e2e/tests`, `e2e/donnees`, `e2e/src`), documentation (matrice des cas E2E, scénarios) | EF-001 à EF-027, EFT-001 à EFT-008 ; A.3.5, A.4.3, A.4.7, A.7.5 |

## Récit
En tant que responsable de l'offre, je veux que chaque fonction livrée qui répond à une exigence fonctionnelle soit exercée par un test
de bout en bout dont les données sont en JSON, afin de prouver la conformité à l'écran et à l'API, pas seulement en intégration.

## Validation au regard du besoin
- Demande du 8 décembre 2026 : « les tests E2E doivent couvrir toutes les fonctionnalités des exigences fonctionnelles ; documente les
  tests E2E à faire dans un fichier .md, puis implémente ceux qui ne sont pas encore faits ; données de test dans des fichiers JSON ».
- La [matrice des cas E2E](../../04_roadmap/03_scenarios_e2e_exigences.md) datait du 26 novembre. Depuis, ST-24 à ST-61 ont livré des
  fonctions sans scénario Playwright. Elle donnait aussi encore pour bloqués (⛔) ou partiels (◐) des flux devenus disponibles :
  GIC, Renal insight, eRDV, renvoi vers l'admission, reprise du système maison, SI-SPIN par simulateur.
- Inventaire (fonction livrée × exigence × aucun test Playwright) : huit écarts, détaillés dans la fiche de scénarios
  [exigences-st62.md](../../../../e2e/scenarios/exigences-st62.md).

## Critères d'acceptation
| ID | Critère | Test |
|---|---|---|
| CA-1 | Les tests à faire sont documentés avant le code : écarts, scénarios « Étant donné · Lorsque · Alors », spécification et données de chacun. | `e2e/scenarios/exigences-st62.md` |
| CA-2 | Chaque écart reçoit une spécification Playwright dont les données sont en JSON, validées au chargement (`e2e/src/donnees.ts`), sans littéral métier dans le test. | `ef003-actes`, `ef012-flux-consolide`, `ef027-activation`, `ef019-regles`, `ef007-pathogene`, `ef006-statut-porteur` |
| CA-3 | Chaque écran traversé est contrôlé par `verifierConformite` (axe-core, mise en page, collisions), y compris dans une modale ouverte. | idem, 4 largeurs |
| CA-4 | La matrice des cas E2E est à jour : nouvelles lignes, statuts ⛔ et ◐ levés quand le flux est livré et testé, écarts restants nommés. | `03_scenarios_e2e_exigences.md` |
| CA-5 | Aucun test ajouté ne dégrade l'état partagé du tenant de démonstration : dans les référentiels bornés à 200 lignes, rien n'est créé à chaque tir hors de ce que le scénario crée à l'écran ; le NAS n'est pas touché ; le déclencheur est identique à celui de `st07a` ; aucune spécification existante ne devient instable. | exécution conjointe des spécifications touchées, 4 largeurs |

## Conception
- **Six spécifications**, une par famille d'écarts, chacune avec son JSON homonyme dans `e2e/donnees/` :
  - `ef003-actes` : acte `BAR^P12` (PR1) de GIC et de Renal insight devenu exposition « Interface » ; rejeu et code inconnu sans effet ;
  - `ef012-flux-consolide` : connecteur coché dans la modale, installation déterminée par `PV1-3.4`, code inconnu en exception, option absente ;
  - `ef027-activation` : type sensible né inactif, activé avec sa justification, « Actif » dans la console ; justification trop courte ;
  - `ef019-regles` : brouillon simulé dans sa modale (EFT-004) ; version à date d'effet future sans effet avant cette date (A.3.5) ;
  - `ef007-pathogene` : taux ventilé par pathogène, cas sans résultat « non attribué » (ST-24) ;
  - `ef006-statut-porteur` : portage déclaré puis levé, deux transmissions vers l'admission (ST-28).
- **Module partagé `e2e/src/surveillance.ts`** : catalogues du laboratoire et des programmes, définition d'un programme, admission
  puis résultat. Ces fonctions viennent de la spécification A.5.1, qui l'importe désormais ; EF-019 et EF-007 s'en servent aussi.
- **`api.ts`** : `definitionRedigee` (brouillon non publié, réutilisé par `definitionFixe`), `designerCatalogueExpositions`,
  `typesIdentifiant`, option `installationParMessage` du connecteur.
- **`transmissions.ts`** : `transmissionsDe` (par nature et objet) et `designerDeclencheur`, auparavant locale à `st44-simulateurs`.
- **État partagé** (revue `gardien-architecture`, B1, B2, M4) : le serveur borne à 200 lignes triées par code les types d'identifiant,
  les définitions évaluées par le moteur, les connecteurs et les installations. Aucune de ces entités n'est donc créée à chaque tir :
  - un type sensible, deux définitions et deux connecteurs sont **fixes par largeur** (`suffixeProjet`) ;
  - le type est désactivé avant et après chaque test, avec contrôle du 204 ;
  - les définitions d'EF-019 visent un organisme dédié et une date d'effet fixe et lointaine (2036-01-01) : elles n'entrent jamais en
    vigueur sur un autre jeu ;
  - seul le connecteur créé dans la modale d'EF-012 a un code unique, comme dans `st01` ;
  - le déclencheur posé est celui de `st07a`. `st07a` cherche désormais sa ligne parmi les décisions de cas : les statuts de porteur
    d'`ef006`, préparés en parallèle, ne la déplacent plus (M1).
- **Assertions sans passage à vide** (M2, M3) : un patient introuvable arrête le test au lieu de rendre `""`. La transmission d'un
  portage se lit à l'API, parce que la file à l'écran ne nomme pas l'élément visé.

## Limites
- **Présence, non compte** : EF-007 vérifie les lignes « SARM » et « non attribué », pas leur numérateur. L'installation des
  programmes est partagée par A.5.1 et les tirs précédents.
- **Fenêtre de lecture** : `casDuPatient` lit les 100 cas les plus récents du tenant. Une absence n'y est prouvée que dans cette fenêtre.
- **Libellés d'écran** dans les tests (« Nouveau connecteur », « Calculer »…) : c'est la pratique des spécifications existantes.
  Les données métier, elles, sont toutes en JSON.
- **CA-3 de ST-28** (renvoi désactivé) reste prouvé en intégration : la désignation est commune au tenant.
- **ESV2** (Q-51) et **Radimage** (Q-60) restent sans E2E : aucun flux n'est livré.
- **Pas d'écran ni d'API nouveaux** : OpenAPI, SLO et `ecrans.json` sont inchangés.

## Grille OWASP
Aucune surface d'attaque nouvelle : seuls des tests et de la documentation changent. Les données restent fictives, sans valeur
d'identifiant réelle ; aucun jeton ni secret n'est versionné (jeton HS256 de développement calculé à l'exécution).

## Statut
Réalisée le 8 décembre 2026 sur `story/st-62-couverture-e2e-exigences`.
- Six nouvelles spécifications (15 tests) et six jeux JSON. A.5.1 et ST-44 sont refactorisées sur les modules partagés ; `st07a`
  cherche désormais sa ligne parmi les décisions de cas.
- **Revue `gardien-architecture`** : non conforme au premier passage.
  - Bloquants : accumulation de types d'identifiant et de définitions (dont des définitions à effet différé), CA-5 inexact.
  - Majeurs : instabilité de `st07a`, assertion d'écran sans preuve dans `ef006`, assertions d'absence qui pouvaient passer à vide,
    accumulation de connecteurs, preuve BDD retirée de la matrice.
  - Tous corrigés le même jour, comme les mineurs, à l'exception de m7 (libellés d'écran dans les tests, pratique existante).
- **Exécution contre la pile conteneurisée** (API 8093, client 5182), 4 largeurs (390, 768, 1280, 1680 px), après corrections :
  - **96 réussis**, 8 ignorés (`st44-simulateurs`, qui exige le profil Docker `simulateurs`, absent de la pile) ;
  - spécifications exécutées : les six nouvelles, `a51-surveillance-programmes`, `ef027-sensibilite`, `st07a-transmissions`,
    `st44-simulateurs` ;
  - les téléphones (Galaxy S21, S21 FE) n'exécutent, par configuration, que `ecrans` et `mt02ter`.
- **Nettoyage de la base de démonstration** (`pci`). Les premiers tirs du jour, avant correction, y avaient laissé neuf définitions
  SARM publiées pour le 2026-12-15.
  - Chacune a reçu une version 2 au 2026-12-16, limitée à l'organisme dédié d'EF-019. Le domaine refuse une date d'effet égale ou
    antérieure à la précédente, d'où ce jour d'écart : seul un résultat SARM prélevé exactement le 2026-12-15 y créerait un cas de
    plus.
  - Restent, inactifs ou sans effet : une dizaine de types `E2E-SENS-######` inactifs, des brouillons `e2e-regle-######` et quelques
    connecteurs uniques.
  - Une base E2E neuve (`pci_e2e`) n'est pas concernée.
- ESLint et `tsc` du projet E2E sans écart.
- **Non exécutés** : suite E2E complète, `st44-simulateurs` avec le profil `simulateurs`, distribution vers le simulateur d'admission
  (A.4.3 reste ◐) — de nuit.
- Incident d'environnement relevé en chemin : `pci-web` (nginx) gardait l'adresse de l'ancien conteneur `pci-api` après sa
  recréation et répondait 502. Corrigé en redémarrant `pci-web`. C'est à surveiller à chaque `docker compose up` qui recrée l'API seule.

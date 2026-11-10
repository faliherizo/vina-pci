# Architecture de solution cible

> Vue d'ensemble pour la réponse à l'appel d'offres. Le détail logiciel (modules, paquets, règles exécutables, contrat d'API)
> est dans [docs/architecture/02-architecture-logicielle.md](../../architecture/02-architecture-logicielle.md) ; les décisions
> dans [docs/adr/](../../adr/README.md).

## 1. Principes

1. **Plateforme SaaS multi-tenant**, une seule version pour tous les clients ; isolation par tenant vérifiable
   ([source unique](07_architecture_multitenant_parametrage.md)).
2. **Aucune référence fonctionnelle figée** : catalogues, règles, formulaires, rôles et identifiants patient sont des données
   versionnées administrées par chaque tenant.
3. **Monolithe modulaire** découpé par contexte métier (DDD), dépendances vers l'intérieur (Clean Architecture), CQRS sans
   event sourcing ; règles vérifiées par des tests d'architecture à chaque construction.
4. Interopérabilité **asynchrone et idempotente** pour les flux entrants (HL7 v2 ADT/ORU via ESV2 ou connecteur direct) ;
   API REST sécurisée pour l'interface et les échanges sortants.
5. Moteur de règles de surveillance **déclaratif**, versionné, simulable et approuvé par la PCI.
6. Données sources conservées avec provenance ; modèle canonique normalisé par correspondances configurables.
7. **Sécurité et vie privée par défaut** : refus par défaut, moindre privilège, masquage, chiffrement des identifiants,
   journal de consultation, minimisation (ENF-021 à ENF-030).
8. Environnements distincts (production, test, et tenant de formation) ; livraison continue contrôlée.
9. Interface web responsive (390 → 1680 px), WCAG 2.2 AA / SGQRI 008 3.0, français de référence, anglais activable par tenant.

## 2. Composants logiques

| Composant | Responsabilité | Module(s) |
|---|---|---|
| Portail web PCI (React) | Écrans métier et console d'administration du tenant | `frontend/` |
| API métier (Spring Boot) | Cas d'utilisation, autorisation, validation | tous les modules |
| Identité et accès | Fédération OIDC avec l'IdP du tenant (Entra ID / AD FS), rôles configurables, portées | `identite`, `commun` |
| Référentiels et configuration | Catalogues, types d'identifiant, formulaires, workflows, publication versionnée | `referentiel`, `configuration` |
| Patients et parcours | Identité patient, identifiants chiffrés, séjours, mouvements | `patient`, `parcours` |
| Surveillance | Définitions versionnées, détection, cas, décisions, dénominateurs | `surveillance`, `laboratoire` |
| Précautions et alertes | Isolements, portage BMR, alertes de mouvement | `precaution`, `alerte` |
| Éclosions | Regroupement, lieux, mesures, clôture | `eclosion` |
| Intégration | Connecteurs, idempotence, correspondances, exceptions, SI-SPIN | `integration` |
| Analytique | Indicateurs, courbes, exports Microsoft (xlsx, docx, pptx) et CSV | `analytique` |
| Audit | Journal d'audit et de consultation, ajout seul | `audit` |
| Plateforme | Registre des tenants, provisionnement, export, destruction | `locataire` (espace plateforme) |

## 3. Pile technologique retenue

| Couche | Choix | Justification |
|---|---|---|
| Serveur | Java 25, Spring Boot 4.1, Maven | Standard de l'équipe, support long terme, écosystème de sécurité |
| Persistance | PostgreSQL 17, `JdbcClient` (SQL explicite), Liquibase | RLS native pour l'isolation ; SQL visible et paramétré ([ADR 0008](../../adr/0008-persistance-jdbc-liquibase.md)) |
| Client | React 19, TypeScript strict, Vite, TanStack Query, react-i18next | Standard de l'équipe |
| Tests | JUnit 6, AssertJ, ArchUnit, Testcontainers, PIT · Vitest, Testing Library, Stryker · Playwright + axe-core | Portes bloquantes des normes |
| Exploitation | Conteneurs OCI, hébergement canadien autorisé par l'organisme (Q-14), sauvegardes chiffrées | ENF-002, ENF-026 |

## 4. Décisions

| Sujet | Décision | Référence |
|---|---|---|
| Isolation multi-tenant | Base partagée, schéma par module, `locataire_id` + RLS forcée, rôle applicatif non propriétaire | ADR 0004 |
| Configuration | Catalogues et configurations versionnés par tenant ; stratégies du code sélectionnées par la configuration | ADR 0005 |
| Identifiants patient | Types configurables ; chiffrement + empreinte ; démasquage audité | ADR 0006 |
| Autorisation | Permissions définies par le code ; rôles et portées définis par le tenant | ADR 0007 |
| Style d'architecture | Monolithe modulaire, DDD, Clean, CQRS sans event sourcing | ADR 0001–0003 |

## 5. Décisions qui dépendent du client

| Sujet | Question |
|---|---|
| Hébergeur et région autorisés ; portée de l'interdiction de sous-contrat | Q-14 |
| Standards et transport ESV2 | Q-07 |
| Interfaces GIC, Renal insight, Medurge | Q-04 |
| Volumes et profondeur d'historique | Q-05 |
| Environnement de formation | Q-06 |
| RTO/RPO, disponibilité contractuelle | ENF-018 (proposition : RPO 15 min, RTO 4 h, SLO 99,9 %) |
| Politiques de rétention | Q-11 |

## Multi-tenant et paramétrage

Les règles transverses sont définies **une seule fois** dans [`07_architecture_multitenant_parametrage.md`](07_architecture_multitenant_parametrage.md).

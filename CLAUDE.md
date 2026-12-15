# Plateforme PCI — prévention et contrôle des infections (Vina IT Solution inc.)

Plateforme SaaS **multi-tenant et multilingue** de surveillance et de prévention des infections nosocomiales. Premier client
visé : Santé Québec Outaouais, appel d'offres **SQO-2627-034-L** (dépôt le **22 décembre 2026 à 10 h**, reporté par l'addenda 02).
Ces règles s'ajoutent aux standards globaux de `~/.claude/CLAUDE.md` et les précisent pour ce dépôt.
En cas de doute, **l'appel d'offres fait foi sur le besoin** (références `DV-p.N` Devis, `RG-x.y` Régie, `CT-x.y` Contrat,
`FS` Formulaire, `FR-n` facteurs de rendement — [convention](docs/SQO-2627-034-L_Dossier_Analyse/01_analyse/03_validation_appel_offres.md)),
**les ADR font foi sur la solution**.

## Lire avant d'écrire du code

| Sujet | Document |
|---|---|
| Validation de l'appel d'offres (à lire en premier) | [docs/SQO-2627-034-L_Dossier_Analyse/01_analyse/03_validation_appel_offres.md](docs/SQO-2627-034-L_Dossier_Analyse/01_analyse/03_validation_appel_offres.md) |
| Index de toute la documentation | [docs/README.md](docs/README.md) |
| Multi-tenant et configuration dynamique (source unique) | [docs/SQO-2627-034-L_Dossier_Analyse/03_architecture/07_architecture_multitenant_parametrage.md](docs/SQO-2627-034-L_Dossier_Analyse/03_architecture/07_architecture_multitenant_parametrage.md) |
| MCD validé | [docs/SQO-2627-034-L_Dossier_Analyse/03_architecture/03_mcd_global.md](docs/SQO-2627-034-L_Dossier_Analyse/03_architecture/03_mcd_global.md) |
| Architecture logicielle, modules, contrat d'API, portes | [docs/architecture/02-architecture-logicielle.md](docs/architecture/02-architecture-logicielle.md) |
| **Où va chaque classe** | [docs/architecture/06-guide-ddd-clean-cqrs.md](docs/architecture/06-guide-ddd-clean-cqrs.md) |
| Normes de développement | [docs/normes/04-normes-de-developpement.md](docs/normes/04-normes-de-developpement.md) |
| Décisions | [docs/adr/](docs/adr/README.md) |
| Récits (stories) et méthode | [docs/SQO-2627-034-L_Dossier_Analyse/05_stories/](docs/SQO-2627-034-L_Dossier_Analyse/05_stories/00_backlog.md) · [docs/recits/README.md](docs/recits/README.md) |
| Vocabulaire | [docs/glossaire.md](docs/glossaire.md) |

## Structure du dépôt

- `backend/` — Java 25, Spring Boot 4.1, Maven. Monolithe modulaire, paquet racine `ca.vinaitsolution.pci`.
- `frontend/` — React 19, TypeScript strict, Vite, TanStack Query, react-i18next, React Router.
- `e2e/` — Playwright, projet séparé ; données de test en JSON (`e2e/donnees/*.json`) validées par `e2e/src/donnees.ts`.
- `docker-compose.yml` — PostgreSQL local ; `docker/postgres/initdb` crée le rôle applicatif soumis à la RLS.
- `simulateurs/` — simulateurs des systèmes externes (ST-44) : SI-SPIN et système d'admission destinataires (HTTP, accusé `MSA`),
  systèmes sources émetteurs (MLLP) ; données fictives, profil Docker `simulateurs`, `outils/tests.sh simulateurs:test`.
- `perf/` — projet JMeter à créer (story PERF-01).
- `pentest/` — tests de pénétration de la pile locale (chaque route de l'OpenAPI, client, MLLP) ; synthèse dans
  [docs/securite/rapport-tests-penetration.md](docs/securite/rapport-tests-penetration.md).

## Commandes

Ports locaux (55432, 8090 et 5180 sont pris par un autre projet) : PostgreSQL **55433**, API **8091** (mesure), **8092** (E2E),
client **5181** ; pile conteneurisée : API **8093**, client **5182**.

```bash
outils/tests.sh aide                                            # chaque famille de tests séparément (voir la liste)
outils/tests.sh serveur:unitaires | serveur:integration | serveur:cible 'PatientControllerTest' | serveur:verify | serveur:install
outils/tests.sh client:verifier | e2e:cible tests/ef020-recherche.spec.ts [-- tout] | rapide
outils/tests.sh e2e:complet | serveur:mutation | client:mutation | perf st13 10 120 | intrusion | tout   # lents : nuit ou fin de semaine
docker compose up -d postgres                                   # base locale
docker compose --profile sqlserver up -d sqlserver             # SQL Server 2022 Developer (ST-70), port 14333, PCI_SQLSERVER_MDP_SA dans .env
docker compose --profile sqlserver up sqlserver-initialisation # base pci et connexions (ADR 0067), PCI_SQLSERVER_MDP_PROPRIETAIRE/_APPLICATION
# API du profil local sur SQL Server (socle et démo seulement, ST-70 c) : PCI_SGBD=sqlserver
#   PCI_LIQUIBASE_CHANGELOG=classpath:db/sqlserver/db.changelog-master.yaml PCI_DB_URL='jdbc:sqlserver://localhost:14333;databaseName=pci;
#   encrypt=true;trustServerCertificate=true;sendStringParametersAsUnicode=false', SPRING_DATASOURCE_PASSWORD et SPRING_LIQUIBASE_PASSWORD
#   tirés du .env, puis java -jar target/pci-api-*.jar --spring.profiles.active=local --server.port=8095
cd backend  && ./mvnw verify                                    # Checkstyle + tests + ArchUnit + portes JaCoCo
cd backend  && ./mvnw verify -Dopenapi.regenerer=true           # régénère docs/api/openapi.json
cd backend  && ./mvnw -Ppitest verify                           # mutation (PIT)
cd backend  && ./mvnw spring-boot:run -Dspring-boot.run.profiles=local
cd backend  && outils/jeton-dev.sh [tenant] [permissions]       # jeton HS256 de développement (profil local)
cd frontend && npm run verifier                                 # ESLint (frontières) + tsc + tests + couverture
cd frontend && VITE_JETON_DEVELOPPEMENT=$(../backend/outils/jeton-dev.sh) npm run dev
cd e2e      && npm install && npx playwright install && npm test
docker compose up -d --build                                    # application complète : base, API 8093, client 5182 (ADR 0010)
docker compose --profile e2e --profile perf build               # toutes les images, outillage E2E et JMeter compris
docker compose --profile e2e run --rm e2e                       # E2E contre la pile conteneurisée (base de démonstration)
docker compose -f docker-compose.yml -f docker-compose.sqlserver.yml up -d --build   # pile complète sur SQL Server (ST-70 z, .env)
docker exec pci-postgres dropdb -U pci_proprietaire --if-exists pci_e2e && docker exec pci-postgres createdb -U pci_proprietaire pci_e2e
PCI_BASE=pci_e2e docker compose --profile e2e run --rm e2e     # E2E sur une base neuve (PCI_BASE à exporter pour toute la séquence)
PCI_PROFILS=local,perf PCI_BASE=pci_perf docker compose --profile perf run --rm perf mt04 10 120   # tir JMeter
cd pentest && npm test && npm run zap && npm run trivy           # tests de pénétration de la pile locale (jamais un environnement client)
```

- Liquibase : un changelog par module (`backend/src/main/resources/db/changelog/<module>/`), changeset publié jamais modifié,
  contexte `demo` (profil local) pour les données d'exemple ; **aucune donnée client versionnée**.
- Tenant de démonstration local : `0f3c2b1a-0000-4000-8000-00000000d3a0` (types NAM, DOSSIER, NAS inactif).
- Connexion locale : page `/connexion`, profils de démonstration de `application-local.yml` ([guide](docs/connexion-demonstration.md), ADR 0018) ;
  aucune page sans session ; les E2E ouvrent la session par la fixture `e2e/src/session.ts` (importer `test` de là, pas de `@playwright/test`).

## Architecture — règles non négociables

1. **Un module = un contexte métier** : `commun`, `referentiel`, `patient`, `audit`, `organisation`, `locataire`, `identite`, `parcours`,
   `integration`, `laboratoire`, `precaution`, `surveillance`, `alerte`, `eclosion`, `exposition`, `analytique`, `configuration`, `evenement`, `notification`, `retention`, `portabilite`, `incident`, `transmission`, `mortalite`, `extraction`, `soutien` (livrés).
2. **Une responsabilité = un paquet** ([ADR 0002](docs/adr/0002-ddd-clean-architecture-paquets.md)) :
   ```
   <module>/domaine/{entite, valeur, evenement, exception, service, politique, fabrique, port}
   <module>/application/{commande, commande/gestionnaire, requete, requete/gestionnaire, vue, critere, validator, port, mappeur}
   <module>/infrastructure/{persistance/{adaptateur, depot, enregistrement, jpa, mappeur, sql}, <externe>/adaptateur, securite, evenement,
                            proprietes, config}
   <module>/api/{controller, dto, mappeur, traducteur}
   frontend <module>/{domaine/{modele, regle, erreur}, application/{port, cas-utilisation, cle},
                      infrastructure/{http, dto, mappeur, navigateur}, ui/{page, modale, composant}}
   ```
3. **Dépendances vers l'intérieur** : `api → application → domaine` ; `infrastructure → application → domaine`. Le domaine
   n'importe ni Spring, ni Jackson, ni JDBC, ni Jakarta ; l'application n'importe aucun cadriciel.
4. **CQRS** ([ADR 0003](docs/adr/0003-cqrs-sans-event-sourcing.md)) : commande = record + `…Gestionnaire.traiter` ; requête = lecture
   d'une vue par un port `…Lecture`, jamais d'agrégat.
5. **Isolation des modules** : un module ne dépend d'un autre que par ses `application.port`, `application.vue` et
   `domaine.evenement` ; un événement publié n'expose que des types neutres (UUID, texte).
6. **Horloge, identifiants, aléatoire injectés** (`Horloge`, `GenerateurIdentifiant`).
6 bis. **Persistance** ([ADR 0009](docs/adr/0009-spring-data-jpa-pour-les-nouveaux-adaptateurs.md)) : nouvelles stories en
   **Spring Data JPA + Hibernate** (entités `…Jpa` en infrastructure, interfaces `…Depot`, adaptateur transactionnel qui
   appelle `PorteeLocataire`, `ddl-auto: none`) ;
   modules livrés en `JdbcClient` jusqu'à leur migration.
6 ter. **Portabilité** ([ADR 0039](docs/adr/0039-persistance-portable-entre-sgbd.md)) : PostgreSQL au dépôt, SQL Server ou Oracle
   après adjudication ; moteur choisi par `pci.sgbd.moteur` ; SQL natif seulement dans `commun.infrastructure.sgbd.<moteur>` ; dette soldée
   (ST-70 d) : aucune construction PostgreSQL, aucun `JdbcClient`, aucune requête native ailleurs (`PortabiliteSgbdTest`, strict).
7. **Objets valeur** plutôt que primitifs ; records immuables ; exceptions métier à `code` stable ; erreurs RFC 9457.
8. **Sécurité en refus par défaut** : toute route est déclarée dans `ReglesAcces<Module>` avec sa permission ; le reste est `denyAll`.
   Permissions définies par le code (déclarées par chaque `ReglesAcces#permissions`), rôles définis par le tenant
   ([ADR 0007](docs/adr/0007-permissions-codees-roles-configurables.md)) et **résolues côté serveur à chaque requête** (MT-07) :
   la revendication `permissions` d'un jeton de tenant est ignorée ; une donnée d'installation se filtre par `PorteeUtilisateur`.
9. **Multi-tenant** ([ADR 0004](docs/adr/0004-multi-locataire-base-partagee-rls.md), [ADR 0011](docs/adr/0011-portee-plateforme-et-registre-des-tenants.md)) :
   tenant issu du jeton (revendication `locataire`), jamais d'un en-tête ; tenant **inscrit et actif** au registre, sinon 401 ;
   console de l'éditeur = jeton `portee: plateforme` limité aux permissions `plateforme.*`, portée plateforme réservée au module
   `locataire` et aux billets de soutien consentis du module `soutien` ([ADR 0060](docs/adr/0060-billets-de-soutien-envoyes-a-l-editeur.md)) ; chaque agrégat porte un `LocataireId`, chaque port de données le reçoit ; chaque table a
   `locataire_id NOT NULL`, clé primaire `(locataire_id, id)`, RLS **forcée** ; chaque adaptateur appelle `PorteeLocataire` ;
   autre tenant → 404.
10. **Aucune référence fonctionnelle figée** ([ADR 0005](docs/adr/0005-configuration-dynamique-par-catalogues.md)) : listes, règles,
    types d'identifiant, formulaires, rôles sont des données du tenant ; le code ne contient que des stratégies sélectionnables.
11. **Renseignements de santé** ([ADR 0006](docs/adr/0006-identifiants-patient-configurables.md), [ADR 0040](docs/adr/0040-nom-du-patient-chiffre.md)) :
    nom et prénom du patient chiffrés (recherche exacte par empreinte du nom complet) ; valeurs d'identifiant chiffrées
    (AES-GCM, clé par tenant), recherche par empreinte HMAC, affichage masqué, démasquage = permission + motif + consignation
    avant divulgation ; **aucune valeur d'identifiant dans une URL, un journal ou un `toString()`**.
12. **Journalisation** (normes §3.4) : SLF4J ; seul `TraitementErreursController` journalise côté API ; aucun renseignement
    personnel, jeton ni secret ; journal de consultation (preuve) distinct du journal applicatif.
13. **Multi-langue** : fr-CA de référence, en-CA ; textes serveur dans `messages.properties` / `messages_en.properties`, client dans
    `frontend/src/commun/i18n/ressources/*.json` ; parité vérifiée des deux côtés.
14. Ces règles sont **exécutables** (`ArchitectureTest`, `ResidenceTest`, `ConventionsTestsTest`, ESLint `boundaries`,
    `pci/nommage`, `pci/structure-aaa`). Ne jamais affaiblir une règle pour faire passer un build : écrire un ADR.

## Tests — portes bloquantes

| Porte | Seuil |
|---|---|
| Couverture lignes / branches agrégée | ≥ 96 % / ≥ 92 % |
| Couverture par classe (JaCoCo `CLASS`) / par fichier (Vitest `perFile`) | ≥ 96 % lignes |
| Paquets `domaine` | 100 % lignes et branches |
| Mutation (PIT / Stryker) | MSI ≥ 80 % global, ≥ 90 % domaine |
| Intégration | Testcontainers PostgreSQL 17, rôle applicatif réel — **jamais H2** |
| Contrat de port | suite partagée exécutée contre chaque implémentation (doublure **et** adaptateur réel) |

**Cadence des tests lourds (poste partagé : ne pas saturer la machine).**
- **E2E ciblés à chaque changement** : ne lancer que les spécifications touchées par la modification, ex.
  `cd e2e && npx playwright test tests/mt04-catalogues.spec.ts tests/ecrans.spec.ts --project=largeur-1280`, puis les 4
  largeurs de ces seules spécifications si l'interface a changé. Un écran nouveau ou modifié implique `ecrans.spec.ts`.
- **Suite E2E complète** (`npm test`, toutes spécifications × 4 largeurs) : **seulement en fin de semaine ou de nuit**, jamais
  à chaque changement ; la signaler comme non exécutée dans le bilan d'une story.
- **Mutation (PIT, Stryker)** et tirs JMeter : même règle — en fin de semaine ou de nuit, ou sur demande explicite.
- Ne jamais laisser tourner un traitement lourd en arrière-plan si l'utilisateur demande une pause.

Tout test suit **Arrange / Act / Assert** (marqueurs explicites, une seule action, `Act & Assert` réservé aux exceptions,
aucune logique). Annoncer les chiffres réels ; une porte non atteinte = livraison incomplète.

## Interface — exigences permanentes

WCAG 2.2 AA / SGQRI 008 3.0 (axe-core à 0 dans chaque état), 390 / 768 / 1280 / 1680 px sans défilement horizontal ni
superposition, cibles ≥ 44 px, aucun libellé en dur, ajout/modification/confirmation en modale native `<dialog>`, listes
paginées côté serveur et client, clés de cache préfixées du tenant. Tout nouvel écran : maquette dans
`docs/SQO-2627-034-L_Dossier_Analyse/07_maquettes_UI/` et entrée dans `e2e/donnees/ecrans.json`.

## Définition de « terminé »

Fiche du récit écrite avant le code · critères couverts par des tests AAA · portes vertes · ArchUnit/ESLint à 0 ·
OpenAPI (`docs/api/openapi.json`) et ligne SLO à jour · ADR si décision structurante · revue par le sous-agent
[`gardien-architecture`](.claude/agents/gardien-architecture.md).

<!-- gitnexus:start -->
# GitNexus — Code Intelligence

This project is indexed by GitNexus as **vina-pci** (4329 symbols, 10711 relationships, 342 execution flows).

> Index stale? Run `node .gitnexus/run.cjs analyze --index-only` from the project root — it auto-selects an available runner. No `.gitnexus/run.cjs` yet? Bootstrap with `npx`, `bunx`, or `pnpm dlx` — e.g. `bunx gitnexus@latest analyze` (npm 11 npx crash; #1939).

## Always Do

- **MUST run impact before editing.** Use `impact({target: "symbolName", direction: "upstream"})` or `node .gitnexus/run.cjs impact "symbolName" --direction upstream --repo .`; report callers, processes, and risk. Never substitute grep for graph analysis.
- **MUST analyze graph changes before committing.** Use `detect_changes({scope: "all"})` (MCP) or `node .gitnexus/run.cjs detect-changes --scope all --repo .` (CLI fallback). `partial: true` or `truncated: true` is not a clean check — a zero means unseen, not unaffected; re-run it. For regression review: `detect_changes({scope: "compare", base_ref: "main"})` or `node .gitnexus/run.cjs detect-changes --scope compare --base-ref "main" --repo .`.
- MUST warn on HIGH/CRITICAL `risk` pre-edit; never use `riskSharedAxes` to waive a HIGH/CRITICAL `risk` warning. Compare File/symbol: MCP File omits axes; Graph-RAG expands File.
- **MUST treat `risk: UNKNOWN` as unresolved, not as low.** An empty caller set is not evidence the symbol is unused — it can also mean the callers are not resolvable by the index (plain-object property access, dynamic dispatch, cross-language calls). `impact` pairs `UNKNOWN` with a `riskNote` saying so. Confirm with a text search before treating the symbol as safe to change or delete; do not proceed on the strength of a zero.
- **MUST use `query({search_query: "concept"})` for concepts/flows, `context({name: "symbolName"})` for a named symbol, or `impact` for blast radius, on read-only callers, dependencies, imports, or execution flow.** Graph first; text search only for empty/`UNKNOWN`/literals.
- For security review, `explain({target: "fileOrSymbol"})` lists taint findings (source→sink flows; needs `analyze --pdg`).

## Never Do

- NEVER edit a function, class, or method before MCP/CLI impact analysis.
- NEVER ignore HIGH or CRITICAL risk warnings from impact analysis, and never read `UNKNOWN` as an all-clear — it means the walk could not answer, which is the one verdict that requires confirming by other means.
- NEVER rename symbols with find-and-replace — use `rename` which understands the call graph.
- NEVER commit before MCP/CLI graph change analysis.

## Resources

| Resource | Use for |
| --- | --- |
| `gitnexus://repo/vina-pci/context` | Codebase overview, check index freshness |
| `gitnexus://repo/vina-pci/clusters` | All functional areas |
| `gitnexus://repo/vina-pci/processes` | All execution flows |
| `gitnexus://repo/vina-pci/process/{name}` | Step-by-step execution trace |

## CLI

| Task | Read this skill file |
| --- | --- |
| Understand architecture / "How does X work?" | `.claude/skills/gitnexus-exploring/SKILL.md` |
| Blast radius / "What breaks if I change X?" | `.claude/skills/gitnexus-impact-analysis/SKILL.md` |
| Trace bugs / "Why is X failing?" | `.claude/skills/gitnexus-debugging/SKILL.md` |
| Rename / extract / split / refactor | `.claude/skills/gitnexus-refactoring/SKILL.md` |
| Tools, resources, schema reference | `.claude/skills/gitnexus-guide/SKILL.md` |
| Index, status, clean, wiki CLI commands | `.claude/skills/gitnexus-cli/SKILL.md` |

<!-- gitnexus:end -->

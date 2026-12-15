# Architecture logicielle — plateforme PCI

> Fait autorité sur la **solution** (le besoin : [dossier d'analyse](../SQO-2627-034-L_Dossier_Analyse/README.md)). Décisions :
> [ADR](../adr/README.md). Où va chaque classe : [guide DDD / Clean / CQRS](06-guide-ddd-clean-cqrs.md). Normes :
> [04-normes-de-developpement](../normes/04-normes-de-developpement.md). Données : [MCD validé](../SQO-2627-034-L_Dossier_Analyse/03_architecture/03_mcd_global.md).

## 1. Vue d'ensemble

| Projet | Technologie | Rôle |
|---|---|---|
| `backend/` | Java 25, Spring Boot 4.1, Maven, `JdbcClient`, Liquibase | API REST, monolithe modulaire, paquet racine `ca.vinaitsolution.pci` |
| `frontend/` | React 19, TypeScript strict, Vite, TanStack Query, react-i18next, React Router | Portail web et console d'administration du tenant |
| `e2e/` | Playwright + axe-core | Parcours, accessibilité, 4 largeurs ; aucune donnée métier en dur (`donnees/*.json`) |
| `docker-compose.yml` | PostgreSQL 17 | Base locale ; rôles `pci_proprietaire` (migrations) et `pci_application` (API, soumise à la RLS) |

Ports locaux : PostgreSQL **55433**, API **8091**, client **5181** (55432, 8090 et 5180 sont pris par un autre projet du poste).

## 2. Modules (contextes métier)

| Module | État | Responsabilité |
|---|---|---|
| `commun` | **Livré** | Noyau minimal : `LocataireId`, `Acteur`, exceptions métier, pagination, horloge et identifiants injectés, sécurité, erreurs RFC 9457 |
| `referentiel` | **Livré (ST-13, MT-04)** | Types d'identifiant patient configurables ; politiques de validation `AUCUNE`, `MOTIF`, `LUHN` ; catalogues génériques (valeurs datées, retrait sans suppression) et correspondances de codes source → valeur (une seule en vigueur par origine, historique) ; ports publiés `VerificationIdentifiants` et `ValeursCatalogue` |
| `patient` | **Livré (ST-13)** | Patient, identifiants chiffrés, recherche par empreinte, démasquage audité |
| `audit` | **Livré (ST-13, MT-05)** | Journal de consultation sensible, en ajout seul ; **journal de configuration** (MT-05, [ADR 0013](../adr/0013-journal-de-configuration-par-interception.md)) : toute commande annotée `@ModificationConfiguration` est journalisée par aspect dans sa transaction, version de l'objet, chaîne d'empreintes SHA-256 par tenant, vérification et export de preuve (CSV, JSON) |
| `locataire` | **Livré (MT-01)** | Registre des tenants (code, langues, fuseau, administrateur initial), suspension / réactivation ; port `RegistreLocataires` (commun) implanté ici : tenant inconnu ou suspendu refusé à chaque requête (ADR 0011). Export et destruction : MT-09 |
| `identite` | **Livré (MT-07, Spring Data JPA / Hibernate)** | Rôles du tenant (permissions déclarées par les modules), utilisateurs, attributions par portée (tenant ou installation) ; résolution des permissions **à chaque requête** (port `ResolutionPermissions`), portée par installation (`PorteeUtilisateur`) ; administrateur initial (MT-01) doté de l'administration des accès |
| `organisation` | **Livré (MT-03, MT-04)** | Installations (période d'activité, fermeture, type tiré du catalogue que le tenant **désigne** dans ses paramètres, lu par le port `ValeursCatalogue`), unités ; port publié `RepertoireInstallations` lu par `patient` (portée « installation » d'un identifiant) |
| `configuration` | À venir (MT-06) | Formulaires, champs configurables, workflows, menus versionnés |
| `parcours` | **Livré (ST-01, ST-04, Spring Data JPA / Hibernate)** | Séjours et mouvements (la sortie est un mouvement ; annulations A12/A13 marquées, localisation calculée) ; ports publiés `EnregistrementParcours` (admission, transfert, sortie, annulation) et `RepertoireSejours` (ST-01 bis) ; lecture filtrée par la portée (MT-07) ; publie `MouvementEnregistre` (admission, transfert) dans l'unité de travail (ST-05) |
| `precaution` | **Livré (ST-04, Spring Data JPA / Hibernate)** | Précautions d'un patient par installation (déclaration, levée définitive), catalogues des types, motifs et motifs de levée **désignés** par le tenant ; portée par installation en lecture et en écriture |
| `integration` | **Livré (ST-01, ST-01 bis, Spring Data JPA / Hibernate)** | Connecteurs, réception HL7 v2 ADT et ORU^R01 (analyseur sans bibliothèque tierce), idempotence par MSH-10, rapprochement d'identité, file des exceptions ; atomicité par `UniteDeTravail` (ADR 0012) |
| `laboratoire` | **Livré (ST-01 bis, Spring Data JPA / Hibernate)** | Résultats et leurs versions (préliminaire, final, corrigé), traduction par les correspondances du tenant dans les catalogues qu'il **désigne** ; port publié `ReceptionResultats` |
| `surveillance` | **Livré (ST-03, Spring Data JPA / Hibernate)** | Définitions versionnées (critères = types fermés du code, paramètres = valeurs du tenant), approbation par une autre personne, évaluation synchrone de chaque résultat reçu (événement `ResultatRecu`), cas détectés ou **déclarés** (ST-02), workflow minimal configurable (catalogues des états et motifs désignés, état initial, transitions), décisions en ajout seul, verrou optimiste ; ports publiés `RepertoireCas` (ST-05) et `ObservationCas` (ST-06), simulation |
| `alerte` | **Livré (ST-05, Spring Data JPA / Hibernate)** | Portages (statut porteur du patient, catalogues des agents et motifs de fin **désignés**), alertes émises à chaque admission ou transfert d'un porteur (écoute synchrone de `MouvementEnregistre`, une par portage et mouvement), file par portée, accusé tracé ; courriel : MT-08 |
| `eclosion` | **Livré (ST-06, Spring Data JPA / Hibernate)** | Éclosions (numéro unique, catégorie, agent, lieux, mesures **désignés**), cas rattachés avec justification tracée, clôture ≥ dernier cas, ligne du temps et courbe épidémique ; signal de regroupement calculé à la lecture (règles du tenant) ; cas lus par le port publié `ObservationCas` de `surveillance` |
| `exposition` | **Livré (ST-03 bis, Spring Data JPA / Hibernate)** | Expositions du patient (types du catalogue **désigné**, installation de la portée, provenance, retrait tracé), modes de dénombrement du tenant (jours ou événements), dénominateurs par installation et période (patients-jours du port publié `PresenceSejours` de `parcours`, agrégats SQL) ; port publié `RepertoireExpositions` (critère `EXPOSITION` de `surveillance`) |
| `configuration` | **Livré (MT-06 a, Spring Data JPA / Hibernate)** | Session de l'utilisateur (permissions effectives, indicateurs visibles) ; composition du tableau de bord du tenant (indicateurs = stratégies du code, ordre et sélection = données du tenant), journalisée (MT-05) ; **formulaires d'événement** (MT-06 b) : champs typés liés aux catalogues, versions, publication par une autre personne ; port publié `RepertoireFormulaires` |
| `evenement` | **Livré (MT-06 b, Spring Data JPA / Hibernate)** | Événements de la fiche patient saisis avec un formulaire publié et **sa version** (MT-CA-5) ; valeurs contrôlées côté serveur (type, obligatoire, bornes, valeur en vigueur) ; portée de saisie par installation ; lecture paginée selon la version de saisie |
| `analytique` | **Livré (ST-08, Spring Data JPA / Hibernate)** | Indicateurs du tenant (formule : programme et états des catalogues **désignés**, dénominateur patients-jours ou exposition, multiplicateur ; version à chaque révision), taux, courbe épidémique et ventilation par installation lus en agrégats SQL par les ports publiés `StatistiquesCas` (`surveillance`) et `RepertoireDenominateurs` (`exposition`) ; exports CSV, XLSX, DOCX, PPTX (stratégies `FormatExport`, Apache POI) ; liste des cas dé-identifiée par pseudonyme propre à l'export, nominative avec permission et motif après consignation de chaque patient (`ExportNominatifProduit` écouté par `audit`, identités par `IdentitesPatients` de `patient`) |

## 3. Paquets et règles exécutables

Arborescence identique dans chaque module ([ADR 0002](../adr/0002-ddd-clean-architecture-paquets.md)) :

```
<module>/domaine/{entite, valeur, evenement, exception, service, politique, fabrique, port}
<module>/application/{commande, commande/gestionnaire, requete, requete/gestionnaire, vue, critere, validator, port, mappeur}
<module>/infrastructure/{persistance/{adaptateur, enregistrement, mappeur, sql}, <externe>/adaptateur, securite, evenement,
                         proprietes, config}
<module>/api/{controller, dto, mappeur, traducteur}
```

| Règle | Test |
|---|---|
| Le domaine ne dépend que de Java et des domaines ; aucune annotation de cadriciel | `ArchitectureTest` règles 1, 6 |
| L'application ne dépend ni de Spring, ni de Jakarta, ni de Jackson, ni de l'infrastructure, ni de l'API | règle 2 |
| L'API ne dépend ni de l'infrastructure ni des agrégats ; l'infrastructure ne dépend pas de l'API | règles 3, 3 bis |
| Un module ne dépend d'un autre que par ses `application.port`, `application.vue`, `domaine.evenement` | règle 4 |
| `now()` et `randomUUID()` interdits hors des adaptateurs communs | règle 7 |
| Aucun cycle, ni entre paquets ni entre modules | règle 8 |
| Chaque méthode de port `…Repository`/`…Lecture` reçoit un `LocataireId` ou un agrégat | règle 9 |
| Pas d'UUID brut dans les ports ; lectures bornées (`Page`, `Optional` ou `@ReferentielBorne`) | règles 10, pagination |
| Décodeur à secret partagé limité aux profils `local` et `test` | règle « secret partagé » |
| Suffixe ⇄ paquet dans les deux sens ; ports = interfaces ; messages = records ; exceptions = `ExceptionMetier` | `ResidenceTest` |
| Tout test suit Arrange / Act / Assert | `ConventionsTestsTest` (Java), règle ESLint `pci/structure-aaa` (TS) |
| Client : frontières de couches et de modules, nommage par dossier, aucun libellé en dur, a11y strict | ESLint `boundaries`, `pci/nommage`, `i18next`, `jsx-a11y` |

### Communication entre modules — exemple livré

```mermaid
flowchart LR
  subgraph patient
    G[CreerPatientValidator] --> P[port TypesIdentifiantPatient]
    A[TypesIdentifiantReferentielAdaptateur<br/>infrastructure.referentiel.adaptateur] -. implémente .-> P
  end
  subgraph referentiel
    V[port publié VerificationIdentifiants<br/>application.port] 
    VA[VerificationIdentifiantsAdaptateur] -. implémente .-> V
    VA --> VG[VerifierIdentifiantGestionnaire] --> POL[politiques LUHN / MOTIF / AUCUNE]
  end
  A --> V
  subgraph audit
    E[IdentifiantDemasqueEcouteur]
  end
  D[DemasquerIdentifiantGestionnaire] -- publie IdentifiantDemasque<br/>domaine.evenement, types neutres --> E
```

La règle de validation d'un identifiant n'existe qu'à un endroit (le module `referentiel`) ; le module `patient` la consomme
par un port publié, traduit par une couche anticorruption. Le module `audit` s'abonne à un événement publié par `patient`, de
façon **synchrone** : si la consignation échoue, la valeur démasquée n'est pas rendue.

## 4. Multi-tenant dans le code

| Mécanisme | Classe / objet |
|---|---|
| Tenant de la requête = revendication `locataire` du jeton validé | `ValidateurLocataire` (rejet à la validation), `ContexteLocataireJetonAdaptateur` |
| Tenant porté par chaque agrégat et reçu par chaque port de données | `LocataireId`, règle 9 d'ArchUnit |
| RLS : portée transactionnelle `app.locataire_id` | `PorteeLocataire`, politiques `isolation_locataire` (Liquibase) |
| Rôle applicatif non propriétaire, sans `BYPASSRLS` | `docker/postgres/initdb`, `InspectionCatalogueTest` |
| Autre tenant → 404 | `RessourceIntrouvable` ; tests `doitIsoler…` |
| Clés de cache client préfixées du tenant | `clesPatient`, `clesReferentiel` |

## 5. Persistance

`JdbcClient` et SQL explicite ([ADR 0008](../adr/0008-persistance-jdbc-liquibase.md)) : requêtes dans `…Sql`, conversion ligne ⇄
enregistrement ⇄ agrégat/vue dans `…Mappeur`, paramètres nommés seulement, tri par liste blanche. Un schéma et un changelog
Liquibase par module ; contexte `demo` pour le profil local (types d'identifiant du tenant fictif), aucune donnée client versionnée.

> **Tranché le 11 novembre 2026 ([ADR 0009](../adr/0009-spring-data-jpa-pour-les-nouveaux-adaptateurs.md)) :** les nouvelles
> stories (depuis MT-07) passent par **Spring Data JPA + Hibernate 7** (entités `…Jpa` en infrastructure, dépôts `…Depot`,
> `ddl-auto: none`) ; les modules livrés restent en `JdbcClient` jusqu'à leur migration.
>
> **Portabilité ([ADR 0039](../adr/0039-persistance-portable-entre-sgbd.md), 4 décembre 2026) :** PostgreSQL au dépôt, SQL Server
> ou Oracle après adjudication. Moteur choisi par `pci.sgbd.moteur` (contrôlé contre l'URL au démarrage) ; variables de session de
> l'isolation déclarées par le port `ContexteSession` (une implémentation par moteur) ; SQL natif réservé au paquet
> `commun.infrastructure.sgbd.<moteur>`, vérifié strictement par `PortabiliteSgbdTest` (aucune construction PostgreSQL, aucun
> `JdbcClient`, aucune requête native ailleurs ; dette soldée par ST-70 d).

## 6. Configuration dynamique et identifiants patient

| Élément | Où | Configurable par le tenant |
|---|---|---|
| Types d'identifiant (code, libellés, portée, validation, sensibilité, masque, unicité, motif) | `referentiel.type_identifiant` | Oui, API `/api/v1/referentiels/types-identifiant` |
| Algorithmes de validation | Stratégies `Politique…` du code, registre `PolitiquesValidationIdentifiant` | Choix et paramètre seulement |
| Chiffrement | `ChiffrementPatientAdaptateur` : AES-256-GCM, clé par tenant dérivée (HKDF), données associées tenant + type ; empreinte HMAC-SHA-256 | Non (invariant de sécurité) |
| Masque | `ValeurMasquee` : jamais plus de la moitié de la valeur visible | Nombre de caractères visibles (0–4) |
| Permissions | `ReglesAcces<Module>` (code) | Les rôles qui les regroupent (MT-07) |

## 7. Contrat d'API

- REST, `/api/v1`, ressources au pluriel en français ; erreurs **RFC 9457** (`type` = `urn:pci:probleme:<code>`, `code` stable,
  `erreurs[]` par champ, `instance` = `urn:pci:requete:<X-Request-Id>`), titre traduit selon `Accept-Language` (fr-CA, en-CA).
- Une **valeur d'identifiant ne passe jamais dans une URL** : la recherche est `POST /api/v1/patients/recherches`.
- Collections paginées (`{elements, page, taille, total, totalPages}`, `taille ≤ 100`) ; référentiels bornés (≤ 200).
- Contrat versionné : [`docs/api/openapi.json`](../api/openapi.json), comparé au code par `ContratApiDocumentationTest`
  (régénération : `./mvnw verify -Dopenapi.regenerer=true`). Chaque opération a sa ligne dans
  [SLI/SLO/SLA](../performance/sli-slo-sla.md) (même test).

| Route | Permission |
|---|---|
| `GET /api/v1/referentiels/types-identifiant` | `referentiel.lire` |
| `POST /api/v1/referentiels/types-identifiant`, `…/{id}/activation`, `…/{id}/desactivation` | `referentiel.administrer` |
| `GET /api/v1/patients/{id}`, `POST /api/v1/patients/recherches` | `patient.lire` |
| `POST /api/v1/patients` | `patient.creer` |
| `POST /api/v1/patients/{id}/identifiants/{identifiantId}/demasquage` | `patient.identifiant.demasquer` |
| `GET /api/v1/referentiels/catalogues`, `…/{id}/valeurs`, `…/{id}/correspondances`, `GET /api/v1/referentiels/resolutions` | `referentiel.lire` |
| `POST /api/v1/referentiels/catalogues`, `…/{id}/valeurs`, `…/valeurs/{valeurId}/retrait`, `…/{id}/correspondances`, `…/correspondances/{correspondanceId}/remplacement` ; `PUT …/valeurs/{valeurId}` | `referentiel.administrer` |
| `GET /api/v1/installations`, `…/types`, `…/parametres`, `…/{id}/unites` | `organisation.lire` |
| `POST /api/v1/installations`, `…/parametres`, `…/{id}/unites`, `…/{id}/fermeture` | `organisation.administrer` |
| `GET /api/v1/plateforme/locataires`, `…/{id}` (jeton de portée plateforme seulement) | `plateforme.locataires.lire` |
| `POST /api/v1/plateforme/locataires`, `…/{id}/suspension`, `…/{id}/reactivation` (idem) | `plateforme.locataires.administrer` |
| `GET /api/v1/acces/permissions`, `…/roles`, `…/utilisateurs`, `…/utilisateurs/{id}/attributions` | `identite.lire` |
| `POST /api/v1/acces/roles`, `…/utilisateurs`, `…/utilisateurs/{id}/desactivation`, `…/reactivation`, `…/attributions`, `…/attributions/{attributionId}/retrait` | `identite.administrer` |
| Toute autre route | refusée (`denyAll`) |

## 8. Journalisation, audit et erreurs

- SLF4J ; seul `TraitementErreursController` journalise (ERROR une fois, avec pile, pour l'imprévu ; jamais pour une exception métier).
- Les objets qui portent une valeur d'identifiant masquent leur `toString()` (testé : `MasquageDesTracesTest`).
- Journal de **consultation** (preuve) distinct du journal applicatif : `audit.consultation_sensible`, en ajout seul (droits SQL
  `SELECT, INSERT`), sans la valeur révélée.
- **Écart connu** aux normes §3.4 : `ContexteJournal` (MDC) et l'intercepteur de journalisation des commandes ne sont pas encore
  livrés ; à faire avec MT-02.

## 9. Portes de qualité (chiffres du 11 novembre 2026, MT-04)

| Porte | Backend | Frontend |
|---|---|---|
| Tests | 493, 0 échec (`./mvnw verify`) | 159, 0 échec (`npm run verifier`) |
| Couverture lignes / branches (agrégé) | 100 % / 99,15 % | 100 % / 99,18 % |
| Couverture par classe / fichier ≥ 96 % | respectée (JaCoCo `CLASS`) | respectée (Vitest `perFile`) |
| Domaine 100 % lignes et branches | respecté | — |
| Analyse statique | Checkstyle 0, ArchUnit 0 | ESLint 0, `tsc` 0 |
| Mutation | PIT au 10 novembre (MT-03) : MSI 90,5 % (759/839), domaine 93,2 % ; MT-04 : à exécuter en fin de semaine | Stryker : non exécuté |
| E2E | — | ciblés MT-03 + MT-04 + écrans : 68 / 68 (4 largeurs) ; dernière suite complète : 99 / 100 (1 dépassement de délai sous charge, MT-03 rejoué 60 / 60) |
| Performance (JMeter) | MT-04 : SLO tenus à 1 et 10 utilisateurs ([verdicts](../../perf/rapports/)) | — |

Cadence : suite E2E complète, mutation et tirs JMeter **en fin de semaine ou de nuit** (CLAUDE.md, poste partagé).

## 10. Décisions ouvertes

| Sujet | Options | Statut |
|---|---|---|
| Persistance des adaptateurs | Spring Data JPA / Hibernate 7 pour les nouvelles stories (ADR 0009, tranché le 11 novembre 2026) ; migration de `referentiel`, `patient`, `audit`, `organisation`, `locataire` | Migration à planifier |
| Résolution des permissions | Résolues côté serveur par `identite` (MT-07, livré) ; revendication `permissions` d'un jeton de tenant ignorée | Fait |
| Émetteur OIDC par tenant | Un émetteur configuré → registre par tenant (MT-02) | Planifié |
| Clé maîtresse par tenant (effacement cryptographique) | Dérivation d'une clé commune (actuel) → clé dédiée dans le coffre (MT-09) | Planifié |

## 11. Résultat des tests de mutation

Exécution du 10 novembre 2026 (`./mvnw -Ppitest verify`, après MT-03) : **MSI global 90,5 %** (seuil 80 %), **domaine 93,2 %**
(seuil 90 %) ; module `organisation` 96,0 % (domaine 97,1 %). Les 5 mutants survivants de MT-03 (accesseurs `nom` /
`activeDu` non observés, borne de `NomStructure`) ont été tués par des tests ciblés. Exécution de MT-04 (catalogues,
correspondances, paramètres) planifiée en fin de semaine. La porte PIT (`mutationThreshold` 80) n'impose pas encore le seuil
de 90 % au seul domaine : à ajouter dans le profil `pitest`.

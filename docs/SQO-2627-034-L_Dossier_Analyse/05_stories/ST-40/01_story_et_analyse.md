# ST-40 — Journalisation acheminée vers un SIEM


> **Addenda 05** (11 décembre 2026) : le gabarit SQ-EXI02 ne s'applique plus. La story reste livrée au titre de B.9 et B.10 (journalisation, sécurité) ;
> les références à SQ-EXI02 ci-dessous sont historiques. Voir [09_analyse_addenda_05.md](../../reponses/09_analyse_addenda_05.md).
## Récit
En tant qu'**analyste de sécurité de Santé Québec**, je veux recevoir dans le SIEM de l'organisation toute la journalisation de la
plateforme, y compris les faits de sécurité consignés dans les journaux de preuve, sans renseignement personnel, afin d'analyser
la bonne santé de la solution et d'être alerté au dépassement des seuils.

## Validation au regard du besoin
- **Addenda 03, SQ-EXI02 § 6.3 (X-6.3)** : « Toute journalisation doit être envoyée dans un SIEM et doit être paramétrée pour les
  besoins de Santé Québec. » Le SIEM analyse ; au dépassement des seuils (définis avec Santé Québec au déploiement), les alertes vont
  au prestataire.
- Exigences : B.9, B.10 (journalisation, sécurité).
- Existant : journal applicatif JSON ECS sur la sortie standard (MT-02 bis) ; journaux de preuve en base (consultations sensibles,
  démasquages, exports nominatifs, transmissions, événements de sécurité). Ces derniers n'apparaissaient pas dans le flux journalisé.

## Conception
- **Un seul flux** : le journal applicatif JSON ECS (format `ecs` de Spring Boot) sur la sortie standard. Le **collecteur de
  l'hébergement** (agent de l'infonuagique ou Fluent Bit) l'achemine vers le SIEM de Santé Québec ; l'application ne porte ni adresse,
  ni secret, ni file d'attente du SIEM ([ADR 0042](../../../adr/0042-journalisation-vers-le-siem.md)).
- **Faits de sécurité** : chaque fait publié (consultation sensible consignée — démasquage, export nominatif, transmission
  externe —, événement de sécurité, message d'intégration en exception) produit **une** entrée du journal `pci.siem`, étiquetée `SIEM`
  (`tags`), en champs ECS : `event.kind`, `event.category`, `event.action`, `event.outcome`, `organization.id` (tenant), `user.id`
  (sujet de l'acteur, s'il est connu). Écrite **après la validation** de la transaction du fait : un fait annulé n'est pas annoncé,
  et une panne du journal ne peut annuler le fait.
- **Refus d'accès** : chaque 401 (authentification refusée) et 403 (accès refusé) produit une entrée étiquetée `SIEM` (`event.outcome:
  failure`, méthode HTTP, statut) ; le tenant et l'utilisateur viennent du contexte du journal quand ils sont connus.
- **Aucun renseignement personnel** : ni patient, ni valeur d'identifiant, ni motif saisi (texte libre), ni chemin de requête
  (il peut porter un identifiant) ; seuls des codes, des identifiants opaques de ressource technique et des comptes.
- **Service** : `service.name`, `service.version`, `service.environment` renseignés (`logging.structured.ecs.service.*`) pour que le
  SIEM distingue les environnements.

## Règles vérifiables
| ID | Règle | Test |
|---|---|---|
| R-1 | Chacun des faits de sécurité publiés (consultation consignée, de chacune des 3 natures ; événement de sécurité ; message en exception) produit une entrée étiquetée `SIEM` étiquetée `SIEM`, avec catégorie, action et issue ECS, tenant et acteur. | `ConsultationSiemEcouteurTest`, `EvenementSecuriteSiemEcouteurTest`, `MessageEnExceptionSiemEcouteurTest` |
| R-2 | Aucune entrée SIEM ne contient le patient, une valeur d'identifiant, le motif saisi ni un chemin de requête. | `ConsultationSiemEcouteurTest`, `RefusAccesSiemTest` |
| R-3 | L'entrée n'est écrite qu'après la validation de la transaction du fait ; un fait annulé n'en produit aucune. | `ConsultationSiemTransactionTest` |
| R-4 | Un 401 et un 403 produisent chacun une entrée étiquetée `SIEM` en échec (méthode, statut). | `RefusAccesSiemTest` |
| R-5 | Le journal est en JSON ECS (étiquette SIEM) avec le service et l'environnement de `application.yml`. | `JournalSiemTest` |

## Interface
Aucune (journalisation et exploitation). Procédure d'acheminement : [docs/exploitation/siem.md](../../../exploitation/siem.md).

## Hors périmètre
- Règles d'analyse et seuils d'alerte **dans le SIEM** : définis avec Santé Québec au déploiement (§ 6.3) ; les métriques
  Prometheus et alertes existantes (`docs/exploitation/alertes-prometheus.yml`) restent la surveillance du prestataire.
- Choix du produit SIEM et de son connecteur : propres à l'hébergement retenu (ADR 0042).

## Bilan des tests (4 décembre 2026)
- Serveur, ST-40 : `JournalSiemTest` (15 tests, dont le rendu par l'encodeur ECS de Spring Boot alimenté par le vrai `application.yml`),
  les trois `…SiemEcouteurTest`, `ConsultationSiemTransactionTest` (validation et annulation, PostgreSQL réel), `RefusAccesSiemTest`
  (401 et 403 de bout en bout) : verts.
- Transverses : `ArchitectureTest`, `ResidenceTest`, `ConventionsTestsTest`, `PortabiliteSgbdTest`, `JournalisationTest`,
  `ContratApiDocumentationTest`, `CorrelationErreursWebTest`, soit 73 tests ; non-régression de la chaîne de sécurité
  (`TraitementErreursControllerTest`, `SliParLocataireTest`, tests web et de jetons, `AvisControllerTest`,
  `FusionPatientsControllerTest`), soit 46 tests. Tous verts ; Checkstyle à zéro.
- Décision d'architecture : un premier relais unique placé dans `audit` créait un cycle `audit` ↔ `incident`. Chaque module annonce
  donc ses propres faits (`ArchitectureTest.aucunCycleEntreModules`).
- Aucune interface : ni maquette, ni E2E.
- **Non exécutés** (fin de série) : `mvn verify` complet avec portes JaCoCo, suite E2E complète, PIT, Stryker, JMeter, intrusion.

## Statut
Livrée le 4 décembre 2026.

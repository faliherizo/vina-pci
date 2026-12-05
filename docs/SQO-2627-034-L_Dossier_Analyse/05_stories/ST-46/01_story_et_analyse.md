# ST-46 — Actes reçus par interface (`PR1`) : interventions et séances de dialyse en expositions

| Épopée | Modules | Exigences |
|---|---|---|
| Interfaces, surveillance | `integration`, `exposition` | B.7.13, B.7.26, B.7.1, B.7.16, A.1.2 ; réponses C-52 et C-79 (addenda 03) ; Q-101 à Q-103 ; [ADR 0051](../../../adr/0051-actes-recus-par-pr1-en-expositions.md) |

## Récit
En tant que conseillère en prévention des infections, je veux que les interventions du bloc opératoire (GIC) et les séances
d'hémodialyse (Renal insight) apparaissent d'elles-mêmes comme expositions dans la fiche du patient, afin de calculer les taux
d'infections du site opératoire et de bactériémies en dialyse sans ressaisir chaque acte.

## Validation au regard du besoin
- **C-52** : interfaces GIC, Renal insight et Medurge valorisées, réalisées en phase 2. **C-79** : interventions et dialyse viennent des
  systèmes existants. ST-46 livre dès maintenant la réception, démontrable contre le simulateur, et ne dépend que de la configuration.
- Hypothèses sans réponse (questionnaire, [§ 3](../../06_questions_client/04_questionnaire_dependances_externes.md)) : Q-101 `BAR^P12`
  HL7 v2.5 avec `PR1` (code, date, chirurgien) ; Q-102 une séance = un `PR1`, patient identifié par le NAM ou le dossier ; Q-103
  Medurge passe par le flux ADT consolidé (aucune interface distincte : rien à réaliser ici).
- Les codes d'acte ne sont pas connus et diffèrent par système : ils sont traduits par les **correspondances** du référentiel (ADR 0005),
  comme les codes du laboratoire (ST-02).

## Critères d'acceptation
| ID | Critère | Test |
|---|---|---|
| CA-1 | Un `BAR^P12` reçu par un connecteur crée, pour chaque `PR1` dont le code a une correspondance en vigueur vers une valeur en vigueur du catalogue des types d'exposition désigné, une exposition du patient rapproché (inscrit s'il est inconnu), dans l'installation du connecteur ou de l'établissement PV1-3.4 (flux consolidé), débutant au moment PR1-5, de provenance « interface », signée `hl7:<système source>`. | `ReceptionActesTest`, `RecevoirActesTest`, `ReceptionActesControllerTest` |
| CA-2 | Le chirurgien PR1-11.1 est traduit vers le catalogue désigné des chirurgiens (ST-37) ; sans catalogue, sans correspondance ou valeur retirée, il n'est pas précisé. Le type de chirurgie n'est jamais déduit du code de la source (ADR 0033, ADR 0051). | `ReceptionActesTest`, `ReceptionActesControllerTest` |
| CA-3 | Le même acte reçu de nouveau (même patient, type et début) ne crée rien : le message est « sans effet ». | `ReceptionActesTest`, `ReceptionActesControllerTest`, `ExpositionRepositoryContrat` |
| CA-4 | Un code sans correspondance, un acte daté d'après aujourd'hui ou un tenant sans catalogue des types désigné ne crée rien (« sans effet »), sans erreur. | `ReceptionActesTest`, `RecevoirActesTest`, `ReceptionActesControllerTest` |
| CA-5 | Un message sans `PR1`, de plus de 50 actes, au code vide ou de plus de 20 caractères, au chirurgien de plus de 40 caractères ou au moment illisible est refusé comme illisible ; un autre événement `BAR` (ex. `P01`) est mis en exception « événement non pris en charge ». | `AnalyseurActesTest`, `RecevoirActesTest` |

## Règles vérifiables
| ID | Règle | Vérification |
|---|---|---|
| R-1 | L'analyse ne conserve ni nom ni identifiant du patient dans un `toString()`. | `AnalyseurActesTest` (`doitTaireLesValeursDIdentifiant…`) |
| R-2 | Le module `integration` ne connaît du module `exposition` que le port publié `EnregistrementActes` et la vue `ActesRecusVue` (types neutres). | `ArchitectureTest`, `ResidenceTest` |
| R-3 | `ExpositionRepository.existe` a le même contrat dans la doublure et dans l'adaptateur JPA, tenant compris. | `ExpositionRepositoryContrat` × 2 |
| R-5 | Le port publié `EnregistrementActes` a le même contrat dans la doublure du module integration et dans l'adaptateur réel : 0 sans correspondance du tenant, 0 pour un acte déjà reçu, une exposition par acte sinon. | `EnregistrementActesContrat` × 2 (`PortsVoisinsFixesActesTest`, `EnregistrementActesAdaptateurTest`) |
| R-4 | Aucun code d'acte ni de chirurgien n'est figé dans le code : tout passe par les correspondances du tenant. | revue, `ReceptionActesTest` |

## Conception
- **integration** : `MessageActes` (scellé `MessageHl7`), `AnalyseurActes` (appelé par `AnalyseurHl7` pour `BAR`),
  `TraitementActesGestionnaire` (rapprochement, installation, remise des actes), branché dans `TraitementMessageGestionnaire`.
- **exposition** : port publié `EnregistrementActes` et vue `ActesRecusVue` ; commande `RecevoirActesCommande` et
  `RecevoirActesGestionnaire` ; `ExpositionRepository.existe` (requête dérivée Spring Data) ; adaptateur publié
  `EnregistrementActesAdaptateur`.
- Aucune table, aucune route, aucun écran nouveaux : la réception passe par `POST /api/v1/integration/connecteurs/{code}/messages` et
  l'écouteur MLLP existants ; l'exposition s'affiche dans la fiche existante (provenance « interface »). OpenAPI et SLO inchangés.

## Séquences
```mermaid
sequenceDiagram
  participant Engin as Engin d'interface (GIC, Renal insight)
  participant Int as integration
  participant Exp as exposition
  participant Ref as referentiel
  Engin->>Int: BAR^P12 (PID, PV1, PR1…)
  Int->>Int: analyser, rapprocher le patient, installation
  Int->>Exp: EnregistrementActes.enregistrer(actes)
  loop chaque acte passé
    Exp->>Ref: resoudre(catalogue des types, système source, code)
    Exp->>Exp: existe ? sinon déclarer (INTERFACE), préciser chirurgien
  end
  Exp-->>Int: nombre d'expositions créées
  Int-->>Engin: ACK (TRAITE ou SANS_EFFET)
```

## MCD local
Aucune entité nouvelle : `exposition.exposition` reçoit des lignes de provenance `INTERFACE`. Le contrôle des doublons lit
`(locataire_id, patient_id, type_id, debut)`.

## Contrat d'API
Inchangé. Le corps du message HL7 accepté par la route de réception s'étend au type `BAR^P12`.

## Grille OWASP
| Risque | Statut | Contrôle | Test |
|---|---|---|---|
| API1 Autorisation au niveau objet | Applicable | Connecteur, patient, catalogues et expositions lus sous la RLS du tenant du jeton du moteur | `ReceptionActesControllerTest`, `ExpositionRepositoryContrat` (autre tenant) |
| API4 Ressources | Applicable | 50 actes au plus par message ; codes bornés (20, 40) | `AnalyseurActesTest` |
| API5 Autorisation par fonction | Applicable | Réception réservée à `integration.recevoir` (route existante) | `IntegrationControllerTest` (`doitReserverLaReceptionAuCompteDuMoteur…`) |
| API6 Flux sensibles | Applicable | Rejouer un message est sans effet (doublons) | `doitLaisserSansEffetLeMemeActeRecuDeNouveau` |
| Injection (A03) | Applicable | Requête dérivée Spring Data paramétrée ; champs HL7 bornés avant usage | `ExpositionAdaptateursTest`, `AnalyseurActesTest` |
| Données sensibles (A02) | Applicable | Aucun identifiant dans un `toString()` ni dans un journal | `AnalyseurActesTest` |
| API2, API3, API7 à API10 | Non applicable | Aucune route, aucun DTO, aucun appel sortant nouveaux | — |

## Statut
Réalisée le 5 décembre 2026 sur `feature/st46-actes-pr1`. Revue `gardien-architecture` : conforme avec réserves (contrat du port
publié absent, code de la source pris pour un type de chirurgie), corrigées le même jour ; les mineurs retenus sont traités ou
documentés dans l'ADR 0051 (doublons concurrents, vigueur à la réception, segment `ROL`).
- Tests ciblés verts : `AnalyseurActesTest` (14), `AnalyseurHl7Test`, `RecevoirActesTest` (5), `ReceptionActesTest` (7),
  `ReceptionActesControllerTest` (3, PostgreSQL), `EnregistrementActesContrat` × 2, `ExpositionAdaptateursTest` et `ExpositionMemoireTest` (contrat), tests de réception
  existants, `ArchitectureTest`, `ResidenceTest`, `ConventionsTestsTest` ; Checkstyle sans écart.
- Couverture : 100 % des lignes et des branches sur chaque classe ajoutée ou touchée.
- **Non exécutés** : scénario du simulateur (attend la fusion de ST-44), suite E2E complète, PIT, Stryker.

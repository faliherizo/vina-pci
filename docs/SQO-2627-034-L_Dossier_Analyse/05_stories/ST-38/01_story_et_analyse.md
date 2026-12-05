# ST-38 — Fusion de dossiers (A40) appliquée automatiquement, tracée, défusion par le pilote

| Épopée | Modules | Exigences |
|---|---|---|
| Intégration ADT et identité du patient | `integration` (analyse HL7, traitement ADT), `patient` (fusions, recherche, rapprochement), client `patient` | EF-020, EF-024 ; addenda 03, réponse 76 (notre Q-33) |

## Récit
En tant que conseillère PCI, je veux que la fusion de deux dossiers décidée dans eClinibase soit appliquée d'elle-même dans la
plateforme, afin de ne suivre qu'un patient ; en tant que pilote, je veux pouvoir défaire une fusion erronée et savoir qui l'a
appliquée ou défaite, et quand.

## Validation au regard du besoin
- **Réponse 76 (addenda 03)** : consolider le patient par le NAM et les dossiers ; **recevoir et gérer les fusions** ; la
  **validation est faite dans eClinibase**, pas dans la solution. Jusqu'ici, toute fusion `A40` allait à la file des exceptions
  (`integration.fusion-a-valider`), ce qui contredit la réponse.
- Les `A47` / `A37` restent hors périmètre faute de confirmation (Q-07 / Q-32 : types de messages disponibles).

## Règles vérifiables
| ID | Règle | Test |
|---|---|---|
| R-1 | Un `A40` (PID = dossier survivant, MRG-1 = identifiants du dossier absorbé) est lu ; un `A40` sans MRG ou sans identifiant MRG est illisible ; le PV1 y est facultatif. | `AnalyseurFusionTest` |
| R-2 | Le survivant est rapproché (ou inscrit) comme pour tout ADT ; l'absorbé est cherché par ses identifiants MRG ; s'il est introuvable, le message est sans effet. | `RecevoirFusionTest` |
| R-3 | La fusion est appliquée sans validation humaine et tracée : survivant, absorbé, message d'origine (contrôle MSH-10), moment. | `FusionsPatientsTest`, `FusionPatientsControllerTest` |
| R-4 | Fusions en chaîne : l'absorbé et le survivant sont d'abord ramenés à leur survivant final ; une fusion déjà acquise est sans effet ; aucun cycle n'est possible ; un patient ne fusionne pas avec lui-même. | `FusionPatientsTest` (domaine), `FusionsPatientsTest` |
| R-5 | Après fusion, un message qui porte un identifiant de l'absorbé est rattaché au survivant. | `FusionPatientsControllerTest` (rapprochement par le port publié) |
| R-6 | La recherche à l'écran ne propose plus le dossier absorbé ; sa fiche reste consultable et annonce le dossier survivant. | `FusionPatientsControllerTest`, `PageFichePatientFusions.test.tsx` |
| R-7 | Le pilote (permission `patient.fusion.defaire`) défait une fusion active avec un motif ; la défusion est tracée (qui, quand, motif) ; une fusion déjà défaite est refusée ; sans la permission, 403. | `FusionPatientsTest`, `FusionsPatientsTest`, `FusionPatientsControllerTest`, `PageFichePatientFusions.test.tsx` |
| R-8 | Les fusions d'un patient (comme survivant ou comme absorbé) se consultent sur sa fiche. | `FusionPatientsControllerTest`, `PageFichePatientFusions.test.tsx`, `ecrans.spec.ts` (fiche patient) |

## Interface
Fiche patient : section « Fusions de dossiers » (liste, lien vers l'autre dossier, bouton « Défaire » ouvrant une modale `<dialog>`
avec motif obligatoire) ; bandeau « Dossier fusionné dans … » sur la fiche d'un dossier absorbé.

## Hors périmètre
- **ST-38 b** : vue consolidée des données antérieures à la fusion (séjours, portages, résultats, expositions, décès, précautions,
  événements restent rattachés au dossier d'origine, consultables depuis sa fiche ; la consolidation demande un port d'équivalences
  dans chacun de ces modules).
- `A47`, `A37` (à confirmer, Q-07 / Q-32).

## Bilan des tests (4 décembre 2026)
- Serveur, ciblés : modules `patient` et `integration`, `ArchitectureTest`, `ResidenceTest`, `ConventionsTestsTest`,
  `PortabiliteSgbdTest`, `ContratApiDocumentationTest` (OpenAPI régénéré, lignes SLO ajoutées) : verts.
- Client : module `patient` 100 % des lignes ; ESLint (frontières) et `tsc` à zéro.
- E2E : `ecrans.spec.ts` et `ef020-recherche.spec.ts` à 1280 px, fiche patient aux 4 largeurs : verts. Les états « dossier
  absorbé » et « modale de défusion » sont contrôlés par axe-core dans les tests client (aucune fusion dans les données de
  démonstration).
- **Non exécutés** (fin de série) : `mvn verify` complet avec portes JaCoCo, suite E2E complète, PIT, Stryker, JMeter, intrusion.

## Statut
Livrée le 4 décembre 2026 (ST-38 a) ; ST-38 b livrée le 4 décembre 2026 : [vue consolidée](02_story_et_analyse_b.md)
([ADR 0047](../../../adr/0047-vue-consolidee-par-port-d-equivalences.md)).

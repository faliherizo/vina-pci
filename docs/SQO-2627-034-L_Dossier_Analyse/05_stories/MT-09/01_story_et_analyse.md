# MT-09 — Audit, export complet et destruction d'un tenant

| Épopée | Modules | Exigences |
|---|---|---|
| Multi-tenant (gouvernance) | `portabilite` (nouveau), `patient` (port publié des identifiants en clair) ; destruction : `locataire` | ENF-027, ENF-029, ENF-025 |

## Découpage (12 novembre 2026)
- **MT-09 a — export complet d'un tenant** (cette section, rang 18) : ENF-027, « tout renseignement obtenu ou produit, sans frais, format
  structuré et couramment utilisé, chaque fois que requis ».
- **MT-09 b — destruction attestée d'un tenant** (rang 18 bis) : ENF-029. Constat : les clés d'un tenant sont **dérivées** des clés
  maîtresses (HKDF, ADR 0006) ; l'effacement cryptographique des sauvegardes exige une graine aléatoire par tenant, détruite avec lui
  (ADR à rédiger avec la story).
- **MT-09 c — dossier de preuves de vérification** (rang 18 ter) : ENF-025 (journaux, configuration, rapports de tests, preuve
  d'isolement).

## Récit (MT-09 a)
En tant qu'administratrice du tenant, je veux obtenir à la demande l'ensemble des données de mon organisation dans un format ouvert,
afin d'exercer la réversibilité prévue au contrat sans dépendre de l'éditeur.

## Règles métier vérifiables
1. **Contenu** : une archive ZIP contenant un fichier CSV (UTF-8, RFC 4180, en-tête) par table du tenant et un `manifeste.json`
   (tenant, moment, version du schéma, puis par fichier : table, nombre de lignes, empreinte SHA-256). Les tables sont découvertes dans
   le catalogue de la base : **toute table portant `locataire_id` est exportée**, sauf les exclusions énumérées et motivées.
2. **Identifiants patient** : remis **en clair** (`patient.identifiant_patient.csv`), déchiffrés par le module `patient` ; jamais la
   valeur chiffrée ni l'empreinte (pseudonyme lié à la clé).
3. **Cohérence** : l'archive est lue dans une seule transaction en lecture seule, sous la RLS du tenant (instantané cohérent).
4. **Divulgation** (ADR 0006) : permission `portabilite.exporter`, **motif** de 5 à 500 caractères ; la demande (acteur, motif,
   moment) est **consignée avant** l'envoi du premier octet, dans un registre en ajout seul consultable paginé.
5. Les binaires sont encodés en Base64 ; aucune valeur d'identifiant n'apparaît dans un journal, une URL ou un message d'erreur.

## Critères d'acceptation
| ID | Critère |
|---|---|
| CA-1 | **Étant donné** un tenant avec patients, cas et configuration, **lorsque** l'export est demandé avec un motif, **alors** l'archive contient un CSV par table du tenant et un manifeste dont les empreintes correspondent aux fichiers. |
| CA-2 | **Étant donné** un patient avec un NAM, **alors** `patient.identifiant_patient.csv` contient le NAM en clair et aucune colonne chiffrée. |
| CA-3 | **Étant donné** une demande sans motif, **alors** elle est refusée sur le champ `motif` et rien n'est consigné ni envoyé. |
| CA-4 | **Étant donné** un export effectué, **alors** le registre montre l'acteur, le motif et le moment. |
| CA-T | L'archive d'un tenant ne contient aucune ligne d'un autre ; toute table à `locataire_id` est exportée ou exclue nommément (test). |

## Grille OWASP
| Risque | Contrôle | Test |
|---|---|---|
| A01 | `portabilite.exporter` ; RLS ; transaction en lecture seule | `PortabiliteControllerTest` |
| A03 | Noms de tables issus du catalogue, validés `[a-z_][a-z0-9_]*` et cités ; aucune saisie dans le SQL | `ArchiveTenantZipAdaptateurTest` |
| A09 | Consignation avant divulgation ; aucune valeur dans les journaux | `PortabiliteControllerTest` |

## Plan de tests
| Critère | Unitaire | Intégration (PostgreSQL réel) | E2E (JSON) | Performance (CSV) |
|---|---|---|---|---|
| CA-1, CA-T | `CsvTest` | `ArchiveTenantZipAdaptateurTest` (couverture du catalogue, autre tenant absent, empreintes) | `mt09-export.spec.ts` | `plans/mt09.jmx` |
| CA-2 | — | `IdentifiantsEnClairAdaptateurTest`, `PortabiliteControllerTest` | — | — |
| CA-3, CA-4 | `PortabiliteDomaineTest`, `CommandesPortabiliteTest` | `PortabiliteControllerTest` | `mt09-export.spec.ts` (`donnees/mt09-export.json`) | — |

Écran : `/administration/portabilite` (demande d'export en modale, registre des exports), UI-48. Décision : ADR 0016.

---


## Bilan MT-09 a (12 novembre 2026)
- Module `portabilite` (ADR 0016) : archive ZIP écrite en flux, un CSV par table du catalogue sous la RLS, instantané REPEATABLE READ,
  manifeste des empreintes SHA-256 ; identifiants en clair par le port publié `IdentifiantsEnClair` (valeur masquée dans `toString()`) ;
  demande motivée consignée avant l'envoi, registre paginé ; écran UI-48.
- Portes : backend `verify` vert (2 026 tests, JaCoCo agrégé et par classe, ArchUnit, Checkstyle, OpenAPI régénéré) ; frontend
  `verifier` vert (552 tests, 100 % des lignes) ; E2E `mt09-export`, `mt08b-retention`, `ecrans` verts aux 4 largeurs.
- Non exécutés (cadence) : PIT/Stryker, tir JMeter `plans/mt09.jmx` (classe X1 à mesurer sur le jeu « volume »).

---

# MT-09 b — Destruction attestée d'un tenant (analyse préalable, 12 novembre 2026)

## Constats
- Seules les **valeurs d'identifiant** sont chiffrées (ADR 0006) ; noms, prénoms, dates de naissance et données cliniques sont en clair
  dans la base, donc dans les sauvegardes. Les clés d'un tenant sont **dérivées** (HKDF) des clés maîtresses et de son identifiant :
  rien de propre au tenant ne peut être détruit pour rendre ses sauvegardes illisibles.
- « Effacement cryptographique des sauvegardes » (ENF-029) n'est donc **pas atteignable** par le logiciel seul, en l'état.

## Portée proposée
1. **Dans le logiciel (MT-09 b)** : destruction des lignes du tenant dans toutes les tables (catalogue, comme l'export, ADR 0016) par une
   fonction de base dédiée (comme ADR 0015), en **portée plateforme**, sur un tenant **suspendu**, avec **double validation** (demande
   par une personne, approbation par une autre, `plateforme.locataire.detruire`) ; attestation conservée au registre de la plateforme :
   tenant, demandeur, approbateur, moment, nombre de lignes détruites par table, empreinte de l'attestation. Le tenant est retiré du
   registre (code libéré seulement après le délai de conservation des sauvegardes).
2. **Sauvegardes (exploitation, ST-12)** : rotation bornée (ex. 35 jours) déclarée dans l'attestation (« les sauvegardes contenant
   le tenant expirent au plus tard le … »), procédure de restauration excluant un tenant détruit.
3. **Évolution à décider (ADR)** : graine aléatoire par tenant (stockée hors sauvegarde de la base, coffre de secrets) entrant dans la
   dérivation des clés, et chiffrement applicatif des champs nominatifs ; ce n'est qu'alors que l'effacement cryptographique devient
   réel. Coût : migration de chiffrement de toutes les valeurs existantes.

Question posée au client (Q-48) : la rotation bornée des sauvegardes, attestée,
satisfait-elle CT-10.15.05, ou l'effacement cryptographique est-il exigé tel quel ?

## MT-09 b — portée livrée (sans dépendance à Q-48)

### Récit
En tant qu'opératrice de la plateforme, je veux détruire définitivement les données d'un tenant à sa demande ou au terme du contrat,
validée par une seconde personne, et remettre une attestation, afin de satisfaire CT-10.15.05 sans effet sur les autres tenants.

### Règles métier vérifiables
1. **Préalables** : tenant inscrit et **suspendu** ; confirmation par la saisie de son **code** ; motif de 10 à 500 caractères ; une
   seule demande par tenant.
2. **Double validation** : la destruction n'a lieu qu'à l'**approbation** par une personne **différente** du demandeur
   (`plateforme.locataires.detruire`, portée plateforme).
3. **Effacement** par la seule fonction `locataire.detruire_tenant` (ADR 0017) : toutes les lignes du tenant dans toutes les tables
   portant `locataire_id` (catalogue, comme l'export), dans une transaction, ordre imposé par les clés étrangères ; le registre des
   tenants garde la ligne (code non réutilisable), marquée suspendue « détruit ».
4. **Attestation** conservée au registre de la plateforme : tenant, demandeur, approbateur, motif, moment, nombre de lignes par table,
   empreinte SHA-256 du contenu canonique, date d'expiration des sauvegardes (`pci.sauvegardes.retention`, déclarée par l'exploitation).
5. Un tenant détruit ne peut être **réactivé**.

### Critères d'acceptation
| ID | Critère |
|---|---|
| CA-1 | **Étant donné** un tenant actif, **alors** la demande de destruction est refusée. |
| CA-2 | **Étant donné** une demande, **lorsque** le demandeur tente d'approuver, **alors** c'est refusé et rien n'est détruit. |
| CA-3 | **Étant donné** une demande approuvée par une autre personne, **alors** toutes les lignes du tenant sont détruites, celles des autres tenants intactes, et l'attestation donne le décompte par table et son empreinte. |
| CA-4 | **Étant donné** un tenant détruit, **alors** sa réactivation est refusée et l'attestation reste consultable. |
| CA-5 | **Étant donné** un code de confirmation erroné, **alors** la demande est refusée sur le champ `codeConfirmation`. |

### Plan de tests
| Critère | Unitaire | Intégration (PostgreSQL réel) | E2E | Performance |
|---|---|---|---|---|
| CA-1, CA-2, CA-5 | `DestructionDomaineTest`, `CommandesDestructionTest` | `DestructionLocataireControllerTest` | API seulement (écran avec MT-01 bis) | — |
| CA-3 | `CommandesDestructionTest` | `EffacementTenantAdaptateurTest` (autre tenant intact, couverture du catalogue) | — | tir hors cadence |
| CA-4 | `CommandesDestructionTest` | `DestructionLocataireControllerTest` | — | — |

L'écran de la console plateforme (demande, approbation, attestation) est livré avec MT-01 bis.


## Bilan MT-09 b (12 novembre 2026)
- Module `locataire` (ADR 0017) : demande motivée confirmée par le code, approbation par une autre personne, effacement par
  `locataire.detruire_tenant` (catalogue, passes successives sur les clés étrangères), attestation (décompte, empreinte SHA-256,
  expiration déclarée des sauvegardes `pci.sauvegardes.retention`) dans la colonne `destruction` du registre ; réactivation refusée.
- Correction en cours de route : une table dédiée `locataire.destruction` élargissait la portée plateforme et violait deux invariants
  de `InspectionCatalogueTest` ; la conception a été changée (colonne du registre) plutôt que le test.
- Portes : backend `verify` vert (2 061 tests) ; E2E `mt09b-destruction` (API) et `mt01-locataires` verts aux 4 largeurs.
- Non exécutés : PIT, tir de destruction en volume (hors heures). Écran : avec MT-01 bis.

---

# MT-09 c — Dossier de preuves de vérification (ENF-025)

## Récit
En tant que responsable de la sécurité de l'organisation, je veux consulter qui a démasqué ou exporté des renseignements, vérifier
que mes données sont isolées des autres organisations et remettre un dossier de preuves à un vérificateur, afin d'exercer le droit de
vérification prévu au contrat (CT-10.15.02 d).

## Constat
Le journal des consultations sensibles (`audit.consultation_sensible`, démasquages et exports nominatifs) est alimenté depuis ST-13
et ST-08 mais **aucune API ne le lit** ; la preuve d'isolement n'existe que sous forme de tests (`InspectionCatalogueTest`).

## Règles métier vérifiables
1. **Journal des consultations** consultable paginé, du plus récent au plus ancien, filtrable par période (≤ 366 jours) et acteur ;
   permission `audit.consultations.lire` ; la consultation ne révèle aucune valeur d'identifiant (seulement patient, élément, nature,
   motif).
2. **Attestation d'isolement** calculée **à la demande** sur le catalogue de la base : pour chaque table portant `locataire_id`, RLS
   activée et forcée, politique d'isolement présente ; rôle applicatif sans `BYPASSRLS` ; tables où il détient `DELETE` ; verdict
   global et moment.
3. **Dossier de preuves** pour une période : archive ZIP contenant le journal de configuration et la vérification de sa chaîne, le
   journal des consultations, l'attestation d'isolement et un manifeste d'empreintes SHA-256 ; permission `audit.preuves.exporter` ;
   la remise est consignée au journal des consultations (nature `DOSSIER_PREUVES`).

## Critères d'acceptation
| ID | Critère |
|---|---|
| CA-1 | **Étant donné** un démasquage effectué, **alors** il apparaît au journal des consultations avec l'acteur, la nature et le motif. |
| CA-2 | **Étant donné** la base de la plateforme, **alors** l'attestation d'isolement est conforme ; une table sans RLS forcée la rendrait non conforme (test). |
| CA-3 | **Étant donné** une période, **alors** le dossier contient les quatre pièces et un manifeste dont les empreintes correspondent. |
| CA-4 | **Étant donné** une période de plus de 366 jours ou inversée, **alors** elle est refusée sur son champ. |
| CA-T | Le journal et le dossier d'un tenant ne contiennent aucune entrée d'un autre. |

Écran : `/administration/preuves` (journal des consultations, isolement, dossier en modale), UI-49.

## Bilan MT-09 c (12 novembre 2026)
- Module `audit` : journal des consultations sensibles lisible (filtres, pagination, RLS) ; attestation d'isolement calculée avec le
  rôle applicatif sur `pg_class`/`pg_policy`/`pg_roles` ; dossier de preuves ZIP (journal de configuration, consultations, isolement,
  manifeste SHA-256), au plus 10 000 consultations ; écran UI-49.
- Écart à la fiche (règle 3) : la remise du dossier n'est pas consignée au journal des consultations (il exige un patient) ; elle est
  tracée par l'entrée « audit.journal.exporter » que l'export du journal de configuration inscrit au journal de configuration.
- Portes : backend `verify` vert (2 076 tests) ; frontend `verifier` vert (561 tests, 100 % des lignes) ; E2E `mt09c-preuves` et
  `ecrans` verts aux 4 largeurs.
- Non exécutés (cadence) : PIT/Stryker, tir JMeter `plans/mt09c.jmx`.

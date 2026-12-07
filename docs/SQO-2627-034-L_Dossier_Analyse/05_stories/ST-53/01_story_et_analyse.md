# ST-53 — Dossier du patient créé par la reprise du système maison

| Épopée | Modules | Exigences |
|---|---|---|
| Interopérabilité, migration | `integration` (reprise, ST-47, ST-48), `patient` (port publié `RepertoirePatients#inscrire`) | Réponse D-99 (addenda 04) ; Q-118 ; B.7.11, B.7.18, B.10.10 ; [ADR 0040](../../../adr/0040-nom-du-patient-chiffre.md), [ADR 0050](../../../adr/0050-reprise-du-systeme-maison-par-gabarit.md) |

## Récit
En tant que pilote du système de prévention des infections, je veux que la reprise des portages et des précautions du système maison
**crée le dossier** d'un usager qui n'existe pas encore dans la plateforme, à partir de son identification dans le fichier, afin
qu'un porteur connu depuis 2011, sans séjour dans les deux ans d'historique ADT, soit reconnu dès son prochain épisode de soins.

## Validation au regard du besoin
- **D-99** : le système maison contient l'**identification de l'usager** (NAM, nom, prénom, date de naissance, adresse, téléphone) et un
  historique depuis environ 2011 ; l'historique ADT chargé ne couvre que **2 ans** (annexe 4, B.7.11).
- Livré par ST-47 et ST-48 : le patient doit **déjà exister** ; sinon la ligne est rejetée (`integration.reprise.patient-introuvable`).
  Un porteur ancien sans séjour récent serait donc perdu, et l'alerte à son admission (ST-05) ne se déclencherait pas.
- **Hypothèse Q-118** (sans réponse) : le dossier est créé à partir du **nom**, du **prénom** et de la **date de naissance**, avec
  l'identifiant de la ligne sous le type choisi ; **adresse et téléphone ne sont pas repris** (inutiles à la PCI, minimisation —
  Loi 25). Le nom est chiffré par le module `patient` (ADR 0040), comme pour un patient reçu par l'ADT.
- Les trois données d'identification sont **facultatives** et absentes du gabarit publié (inchangé) : le pilote les désigne dans la
  description des colonnes. Sans elles, le comportement de ST-47 et ST-48 est inchangé.
- Un rapprochement trouvé l'emporte toujours : aucun dossier n'est créé pour un patient connu ; une ambiguïté reste rejetée.

## Critères d'acceptation
| ID | Critère | Test |
|---|---|---|
| CA-1 | Portages et précautions : NOM, PRENOM et NAISSANCE sont des données facultatives désignables ; le gabarit publié est inchangé. | `ReprisePortagesDomaineTest#doitLireLIdentiteDesignee`, `#doitAccepterUneNaissanceIso`, `ReprisePrecautionsDomaineTest#doitLireLIdentiteDesignee`, tests CA-1 de ST-47/48 |
| CA-2 | Patient introuvable et identité complète : le dossier est créé (identifiant de la ligne sous le type choisi), puis la ligne est reprise. | `ReprendrePortagesTest#doitCreerLePatientAbsent`, `ReprendrePrecautionsTest#doitCreerLePatientAbsent`, `RepriseControllerTest#doitCreerLePatientAbsentPuisReprendreSonPortage` |
| CA-3 | Identité partielle (une ou deux des trois données) : ligne rejetée, code `integration.reprise.identite-incomplete`. | `ReprisePortagesDomaineTest#doitRefuserUneIdentitePartielleOuUneNaissanceIllisible`, `ReprisePrecautionsDomaineTest#doitLireLIdentiteDesignee` |
| CA-4 | Date de naissance illisible : ligne rejetée, code `integration.csv.date-illisible`. | `ReprisePortagesDomaineTest#doitRefuserUneIdentitePartielleOuUneNaissanceIllisible` |
| CA-5 | Patient trouvé : aucun dossier créé, même si l'identité est fournie ; patient ambigu : ligne rejetée comme avant. | `ReprendrePortagesTest#doitPreferLePatientTrouve` |
| CA-6 | Refus du module `patient` (ex. date de naissance future, type exigeant une installation) : ligne rejetée avec le code du refus. | `ReprendrePortagesTest#doitRejeterUnRefusDInscription`, `RepriseControllerTest#doitRejeterLaCreationRefuseeParLeModulePatient` (type `INSTALLATION` → `patient.identifiant.installation-requise`) |
| CA-7 | Le rapport compte la ligne comme reprise ; aucune valeur d'identification n'apparaît dans un rapport, un journal ni un `toString()`. | `ReprisePortagesDomaineTest#doitTaireLIdentite`, `RepriseControllerTest#doitCreerLePatientAbsentPuisReprendreSonPortage` |
| CA-8 | Écran UI-91 : la description des colonnes propose Nom, Prénom et Date de naissance (facultatives) pour les portages et les précautions. WCAG 2.2 AA. | `descriptionReprise.test.ts`, `PageReprise.test.tsx` (« transmet l'identité de l'usager désignée… », axe-core à 0) |

## Conception
- `ChampPortageRepris` et `ChampPrecautionReprise` reçoivent `NOM` (100), `PRENOM` (100), `NAISSANCE` (30), facultatifs ; le gabarit
  ne leur désigne aucune colonne.
- `integration.domaine.valeur.IdentiteReprise` (nom, prénom, date de naissance ; `toString()` masqué) ; les lignes lues portent une
  `Optional<IdentiteReprise>`.
- `CadreRepriseGestionnaire#reprendre` : patient introuvable et identité présente → `RepertoirePatients#inscrire` (identifiant de la
  ligne, sans installation), puis confiance au module propriétaire ; refus métier → ligne rejetée avec son code.

## Hors de cette story
- Notes complémentaires et prélèvement d'origine : ST-54.

## Remarques de conception
- Un type d'identifiant de portée **installation** (numéro de dossier) ne permet pas la création : la reprise ne porte pas
  d'installation, le module `patient` refuse et la ligne est rejetée avec son code. La création suppose donc un type de portée tenant
  (NAM), ce que décrit D-99.
- Si la ligne est ensuite refusée par le module propriétaire (agent sans correspondance), le dossier créé demeure : la relance le
  trouve par rapprochement et ne le recrée pas.

## Séquences
**Nominal — usager absent, identité désignée.**
1. Le pilote décrit le fichier (forme « Décrit ci-dessous ») et désigne les colonnes du nom, du prénom et de la date de naissance.
2. La lecture (`LectureIdentite`) produit une `IdentiteReprise` complète, ou refuse la ligne (identité partielle, naissance illisible).
3. `CadreRepriseGestionnaire#reprendre` rapproche le patient par `RepertoirePatients` ; **introuvable et identité présente** →
   `RepertoirePatients#inscrire` (module `patient` : chiffrement du nom, ADR 0040 ; règles du type d'identifiant). Patient trouvé →
   aucune création. Patient ambigu → ligne rejetée comme avant.
4. La ligne est confiée au module propriétaire (portage ou précaution) et comptée « reprise ».

**Erreurs.**
| Cas | Où | Réponse |
|---|---|---|
| Identité partielle | `LectureIdentite` | 201, ligne rejetée `integration.reprise.identite-incomplete` |
| Naissance illisible | `LectureIdentite` | 201, ligne rejetée `integration.csv.date-illisible` |
| Refus du module `patient` (naissance future, type exigeant une installation…) | `inscrire` | 201, ligne rejetée avec le code du refus |

## MCD local
Aucune table nouvelle : le dossier créé est un `PATIENT` du module `patient` (nom chiffré, identifiant chiffré et empreinte) ;
`integration` ne conserve que le numéro de ligne et les volumes.

## Contrat d'API
| Opération | Permission | Changement |
|---|---|---|
| `POST /api/v1/integration/reprises/{portages,precautions}` | `integration.migrer` | `DescriptionRepriseDemande.colonnes` admet `NOM`, `PRENOM`, `NAISSANCE` (facultatives) ; gabarit publié inchangé |

## Grille OWASP
| Risque | Statut | Contrôle | Test |
|---|---|---|---|
| API1 Autorisation au niveau objet | Applicable | Le patient est cherché puis créé dans le tenant de la reprise seulement (RLS, `PorteeLocataire` du module `patient`) | `RepriseControllerTest#doitCreerLePatientAbsentPuisReprendreSonPortage` |
| API3 Propriétés | Applicable | Aucune valeur d'identification au rapport, au journal ni dans un `toString()` (`IdentiteReprise[***]`) | `ReprisePortagesDomaineTest#doitTaireLIdentite` |
| API4 Ressources | Applicable | Nom et prénom bornés à 100 caractères, date à 30 ; bornes de fichier de ST-47 | `ReprisePortagesDomaineTest` |
| **API5 Autorisation par fonction** | **Applicable — extension assumée** | Le détenteur d'`integration.migrer` crée des dossiers sans `patient.creer` : acte de mise en service signé et conservé au rapport, permission confiée au seul pilote (ADR 0050, complément ST-52 à ST-54 ; javadoc de `ReglesAccesIntegration.MIGRER`) | `RepriseControllerTest#doitCreerLePatientAbsentPuisReprendreSonPortage` |
| Données sensibles (A02, A09) | Applicable | Nom chiffré par le module `patient` (ADR 0040), identifiant chiffré et cherché par empreinte (ADR 0006) | contrats du module `patient` |
| Injection (A03) | Applicable | CSV lu par automate, date validée, aucun SQL composé | `ReprisePortagesDomaineTest` |
| API7, API10 | Non applicable | Aucun appel sortant | — |

## Plan de tests
- **Domaine (100 %)** : `ReprisePortagesDomaineTest` (identité désignée, partielle, ISO, masquée), `ReprisePrecautionsDomaineTest`.
- **Application** : `ReprendrePortagesTest`, `ReprendrePrecautionsTest` (création, patient trouvé, refus d'inscription).
- **Intégration** : `RepriseControllerTest` (création puis reprise ; refus du type `INSTALLATION`).
- **Client** : `descriptionReprise.test.ts`, `PageReprise.test.tsx`.
- **E2E** : `st47-reprise.spec.ts` « ST-53, ST-54 : l'usager absent est créé… » (fichier décrit, type NAM), quatre largeurs.

## Statut
Livrée le 7 décembre 2026 (branche `story/st-53-patient-cree-par-reprise`, commit 8f41d96), vérifiée avec ST-52 et ST-54 :
- **Suite serveur complète** (`./mvnw verify`, branche ST-54 qui contient ST-52 et ST-53, 7 décembre 2026) : 4 783 tests verts,
  ArchUnit, Checkstyle et `ContratApiDocumentationTest` verts ; portes JaCoCo vertes après l'ajout des tests des types « origine »
  (commit 22fd19a, revérifiées par `jacoco:check`).
- **Client** (`npm run verifier`) : 1 250 tests verts, 100 % des lignes ; porte de branches par fichier verte (commit 969957d).
- **E2E ciblés aux quatre largeurs** : `st47` à `st50` et `ecrans.spec.ts`, 588 tests verts. Seul `st47` « agent non retenu »
  échouait, sur une attente fausse (2 lignes hors portée au lieu de 3 : la ligne au dossier inconnu porte aussi l'agent écarté) ;
  l'attente est corrigée.
- **Revue `gardien-architecture` du 7 décembre 2026** : non conforme (fiches incomplètes, ADR 0050, contrat de port, MCD,
  glossaire, E2E, SLO), corrigée le jour même.
- **Non exécutés** (cadence des tests lourds) : suite E2E complète, PIT, Stryker, tir JMeter des reprises.

# ST-39 — Nom du patient chiffré et recherche par empreinte

| Épopée | Modules | Exigences |
|---|---|---|
| Protection des renseignements | `patient` (domaine, application, infrastructure, API), client `patient` | B.10.10 ; EF-020 ; addenda 03, réponse 63 ; décision D-5 |

## Récit
En tant que responsable de la protection des renseignements personnels, je veux que le nom des patients soit illisible pour les
administrateurs de la base, afin que seule l'application, au service d'un utilisateur autorisé, puisse l'afficher.

## Validation au regard du besoin
- **Réponse 63 (addenda 03)** : le **nom** et le **NAM** doivent être illisibles par les administrateurs.
- **D-5 (utilisateur, 4 décembre 2026)** : chiffrer le nom ; recherche sur le nom complet et la date de naissance ; la recherche par
  fragment de nom n'est plus offerte ([ADR 0040](../../../adr/0040-nom-du-patient-chiffre.md)).

## Règles vérifiables
| ID | Règle | Test |
|---|---|---|
| R-1 | Un patient créé n'a aucune forme en clair de son nom en base : nom et prénom chiffrés, empreinte du nom. | `PatientControllerTest.doitRangerLeNomChiffreSansAucuneFormeEnClair`, `ChiffrementPatientAdaptateurTest.doitChiffrerLeNomSansLaisserLireLeTexte` |
| R-2 | Le nom déchiffré n'est rendu que pour le patient et le tenant auxquels il appartient. | `ChiffrementNomsContrat` (doublure et adaptateur AES-GCM) |
| R-3 | La recherche trouve le nom de famille complet sans égard aux accents, à la casse ni aux espaces de bord. | `PatientControllerTest.doitRechercherParLeNomCompletSansTenirCompteDesAccents`, `RechercherPatientsTest`, contrat client `PatientGateway` |
| R-4 | Un fragment de nom ne trouve plus personne. | `PatientControllerTest.doitNePlusTrouverUnPatientParUnFragmentDeSonNom`, contrat client `PatientGateway` |
| R-5 | Le tri par nom est refusé ; le tri par défaut est la création, les plus récents d'abord. | `PatientControllerTest.doitRefuserLeTriParNomDevenuImpossible`, `RecherchePatientsMappeurTest`, `PatientLectureAdaptateurTriTest` |
| R-6 | Les noms écrits en clair avant la story sont lus tels quels, puis chiffrés et effacés par la tâche planifiée, tenant par tenant, lot par lot ; un tenant en échec n'arrête pas les suivants. | `NomsEnClairAdaptateurTest`, `ChiffrerNomsEnClairTest`, `ChiffrementNomsPlanifieTest` |
| R-7 | Le nom recherché n'apparaît dans aucune trace. | `RecherchePatientsMappeurTest.doitMasquerLeNomEtLaNaissanceRecherchesDansLesTraces`, `ChiffrerNomsEnClairTest.doitTaireLeNomDansLesTraces` |
| R-8 | L'export nominatif reste trié par nom (après déchiffrement). | `IdentitesPatientsAdaptateurTest` |

## Interface
Le champ de l'écran **Patients** devient « Nom de famille (complet) » / « Last name (full) ». Aucun nouvel écran.

## Hors périmètre
Suppression des colonnes en clair (changeset ultérieur, une fois toutes les installations migrées) ; clé gérée par l'organisme
(BYOK, question Q-25 / Q-71).

## Statut
Livrée le 4 décembre 2026.

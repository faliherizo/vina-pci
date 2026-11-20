# ST-16 — Séjour enrichi (médecin, spécialité, diagnostic, raison d'admission) ; taux par médecin et par période financière

| Épopée | Modules | Exigences |
|---|---|---|
| Parcours, analytique | `parcours`, `integration`, `surveillance`, `analytique`, `referentiel` | B.7.11, A.1.5, A.1.8, A.7.1, A.7.2 ; Q-64, Q-68 (ouvertes), Q-05 |

Découpage : **ST-16 a** — séjour enrichi, réception ADT et liste des séjours triable (règles 1 à 7) ; **ST-16 b** — taux ventilés par
médecin, spécialité, unité et période financière, calendrier financier du tenant (règles 8 à 13). ST-16 b suppose ST-16 a livrée.

## Récit
En tant que conseillère PCI, je veux que chaque séjour porte son médecin traitant, sa spécialité (service), son diagnostic et sa raison
d'admission, afin de trier les séjours selon ces caractéristiques et de calculer les taux d'incidence par médecin, par service, par
unité et par période financière, comme le demande la direction.

## Validation au regard du besoin
- **B.7.11** (obligatoire) : l'historique ADT chargé (2 ans) comprend transferts, **diagnostic**, **raison d'hospitalisation ou de
  consultation**, statut porteur BMR (déjà couvert par ST-05), **médecin et spécialité d'admission**. Le chargement passe par les lots
  HL7 rejoués dans la réception courante (ADR 0023) : enrichir la réception ADT enrichit donc aussi l'historique.
- **A.1.5** (obligatoire) : taux d'incidence par unité, **par médecin**, par groupe de patients. **A.1.8** (obligatoire) : taux par
  1 000 ou 10 000 jours-présence **par service, médecin, unité de soins, établissement, période financière et année**. ST-08 ne
  ventile que par installation (EF-007) et sur une période calendaire.
- **A.7.1** : parcours avec lieu, durée, service et **médecin traitant**. **A.7.2** : tri selon **spécialité**, **raison d'admission**,
  **durée d'hospitalisation**, sexe, âge. Le sexe existe depuis ST-13 bis ; l'âge découle de la date de naissance (état civil).
- ADR 0005 : spécialités et raisons d'admission sont des **catalogues du tenant** désignés par rôle (`parcours.specialite`,
  `parcours.raison-admission`, mécanisme de désignation de ST-13 bis) ; les codes des systèmes sources sont traduits par les
  **correspondances** (MT-04, règle 7). Le calendrier financier est une **donnée du tenant**, jamais une règle du code.
- **Q-64** (ouverte) : présence de PV1-7, PV1-10, PV1-17, PV2-3 et DG1 dans les ADT d'eClinibase. **Q-68** (ouverte) : calendrier
  financier applicable. La version de base repose sur les hypothèses H-1 à H-6 ci-dessous ; aucune n'est figée dans le code.

## Hypothèses (à confirmer par Q-64 et Q-68)
| ID | Hypothèse | Si elle tombe |
|---|---|---|
| H-1 | Médecin traitant = **PV1-7** (XCN : code^nom^prénom) ; médecin admettant = **PV1-17**. | Champ lu changé dans `AnalyseurHl7` seulement. |
| H-2 | Spécialité (service) = **PV1-10** (*hospital service*), code du système source. | Idem. |
| H-3 | Raison d'admission = **PV2-3** (*admit reason*, CE), code du système source. | Idem. |
| H-4 | Diagnostic d'admission = premier **DG1** de type `A` (DG1-6), sinon le premier DG1 ; code (DG1-3.1), libellé (DG1-3.2) et système de codage (DG1-3.3) conservés tels que reçus (CIM-10-CA, ~17 000 codes : pas un catalogue à maintenir par le tenant). | Le diagnostic devient un catalogue désigné, sans changer le modèle de lecture. |
| H-5 | Le médecin et la spécialité retenus pour un taux sont ceux **du séjour** (dernière valeur reçue), pas un historique horodaté des changements de médecin en cours de séjour. | ST-16 c : historique des affectations du médecin (mouvement « changement de médecin »). |
| H-6 | Calendrier financier du réseau : exercice du 1er avril au 31 mars, **13 périodes** contiguës. Le tenant saisit ou génère ses périodes ; le code ne connaît que des **stratégies de génération** (13 périodes de 28 jours ajustées à la fin de l'exercice, 12 mois). | Le tenant saisit son calendrier ; aucune modification du code. |

## Règles vérifiables

### ST-16 a — séjour enrichi
1. **Contexte clinique d'un séjour** : médecin traitant, médecin admettant, spécialité, raison d'admission, diagnostic d'admission ; tous
   **facultatifs**. Une valeur absente du message laisse la valeur connue inchangée ; une valeur présente la remplace.
2. **Réception** : A01 fixe le contexte clinique ; A02 et **A08** le mettent à jour (A08 cesse d'être « sans effet » lorsqu'il porte un
   contexte clinique et que le séjour existe ; séjour inconnu : `SANS_EFFET`, comme aujourd'hui). Rien n'est attribué par défaut.
3. **Codes source conservés, traduction à la lecture** ([ADR 0027](../../../adr/0027-contexte-clinique-du-sejour-et-rattachement-des-cas.md)) :
   la spécialité et la raison d'admission sont enregistrées sous la forme (système source, code) ; leur libellé est la valeur du catalogue
   désigné obtenue par la correspondance **en vigueur au jour de la lecture**. Un code sans correspondance n'empêche **pas** l'admission
   (les alertes à l'admission priment) : il s'affiche « Non traduit (code) » et figure dans la liste des codes non traduits des
   paramètres du parcours. Une correspondance ajoutée plus tard s'applique rétroactivement, historique chargé compris (B.7.11).
4. **Médecins** : répertoire des médecins du tenant alimenté par la réception (clé : système source + code PV1-7.1 ou PV1-17.1 ; nom et
   prénom = dernière valeur reçue). Le code seul, sans nom, suffit. Aucun médecin n'est saisi à la main dans la version de base.
5. **Diagnostic** : code, libellé et système de codage tels que reçus ; longueurs bornées (code ≤ 20, libellé ≤ 250) ; jamais dans un
   journal, une URL ni un `toString()` (renseignement de santé, normes §3.4).
6. **Liste des séjours** (A.7.1, A.7.2) : liste paginée côté serveur des séjours d'une installation dont l'admission tombe dans une
   période (≤ 366 jours), filtrable par unité courante, spécialité, raison d'admission, médecin traitant, durée minimale et maximale
   (jours) ; triable par date d'admission, **durée de séjour**, spécialité, raison d'admission, médecin. Durée = sortie − admission, ou
   horloge − admission pour un séjour en cours. Aucun nom ni identifiant de patient dans la liste : lien vers la fiche (comme le registre).
   Tri par sexe et par âge : **ST-16 a'** (jointure avec le port publié du patient de ST-07 c, `DonneesDeclarationPatient`) — reporté,
   consigné au planificateur.
7. Permissions : `parcours.lire` (liste, contexte sur la fiche) ; `parcours.administrer` (nouvelle, désignation des catalogues du
   parcours et consultation des codes non traduits — la désignation reste `referentiel.administrer`, ST-13 bis).

### ST-16 b — taux ventilés et calendrier financier
8. **Rattachement du cas au séjour** : à la création d'un cas, le séjour déjà résolu pour l'acquisition (ST-17) est **conservé sur le
   cas** (`sejour_id`, facultatif). Les cas antérieurs restent « sans séjour » (aucune reprise inter-modules dans cette story).
9. **Axes de ventilation** — stratégies fermées du code : `INSTALLATION` (existant), `UNITE`, `SPECIALITE`, `MEDECIN`,
   `PERIODE_FINANCIERE`. Numérateur d'un axe : cas du programme aux états retenus, attribués à la valeur de l'axe **du séjour du cas**
   (unité : unité où se trouvait le patient au début du cas). Dénominateur : **patients-jours** des séjours portant cette valeur (unité :
   jours de présence dans l'unité, mêmes conventions que ST-03 bis — jour d'admission compté, jour de sortie non compté).
10. Les cas sans séjour, ou dont le séjour n'a pas de valeur pour l'axe, forment la ligne « Non attribué » (numérateur seulement, taux
    non calculé). La somme des numérateurs ventilés égale le numérateur global (aucun cas perdu ni compté deux fois).
11. **Calendrier financier** du tenant : exercices nommés (ex. « 2026-2027 »), chacun formé de périodes numérotées, **contiguës, sans
    chevauchement**, couvrant exactement l'exercice (≤ 366 jours). Le tenant les saisit ou les génère par une stratégie (H-6) puis les
    corrige. Modification journalisée comme configuration (`analytique.calendrier.definir`, ADR 0013). Un exercice dont un taux a été
    exporté reste modifiable : l'export porte la date de production.
12. **Taux par période financière et par année** : pour un exercice, une ligne par période (numérateur, patients-jours, taux) et une
    ligne « Exercice » ; la période d'analyse saisie peut aussi être choisie comme « période financière n de l'exercice ». Sans calendrier
    défini : axe indisponible (`analytique.calendrier.absent`), aucune valeur par défaut.
13. Permissions : `analytique.lire` pour tous les axes sauf `MEDECIN`, qui exige **`analytique.ventiler-medecin`** (nouvelle) : un taux
    nominatif par médecin est une donnée de performance d'une personne ; `analytique.administrer` pour le calendrier. Exports : les
    formats existants (et PDF, ST-08 bis) avec la même ventilation.

## Critères d'acceptation
| ID | Critère |
|---|---|
| CA-1 | **Étant donné** un A01 portant PV1-7, PV1-10, PV2-3 et un DG1 de type A, et des correspondances pour la spécialité et la raison, **lorsque** il est reçu, **alors** la fiche du patient affiche pour ce séjour le médecin traitant, la spécialité, la raison d'admission et le diagnostic. |
| CA-2 | **Étant donné** un séjour existant, **lorsque** un A08 change le médecin traitant, **alors** le séjour porte le nouveau médecin et le message est `TRAITE` ; un A08 sans contexte clinique reste `SANS_EFFET`. |
| CA-3 | **Étant donné** un code de spécialité sans correspondance, **lorsque** l'A01 est reçu, **alors** le séjour est créé, la spécialité s'affiche « Non traduit (CODE) » et le code figure dans les codes non traduits ; **lorsque** la correspondance est ajoutée, **alors** le séjour affiche la spécialité traduite. |
| CA-4 | **Étant donné** trois séjours de durées 2, 9 et 30 jours, **lorsque** je filtre la liste des séjours sur une durée minimale de 7 jours triée par durée décroissante, **alors** j'obtiens 30 puis 9. |
| CA-5 | **Étant donné** deux médecins dont les séjours totalisent 400 et 600 patients-jours et 2 et 3 cas, un multiplicateur de 1 000, **lorsque** je calcule l'indicateur ventilé par médecin, **alors** j'obtiens 5,0 et 5,0 pour 1 000 jours-présence, et la somme des numérateurs vaut 5. |
| CA-6 | **Étant donné** une utilisatrice sans `analytique.ventiler-medecin`, **lorsque** elle demande l'axe `MEDECIN`, **alors** la réponse est 403 ; les autres axes lui restent permis. |
| CA-7 | **Étant donné** un exercice 2026-2027 de 13 périodes généré puis enregistré, **lorsque** je calcule l'indicateur par période financière, **alors** j'obtiens 13 lignes et une ligne « Exercice » dont le numérateur est la somme des 13. |
| CA-8 | **Étant donné** des périodes qui se chevauchent ou laissent un trou, **lorsque** j'enregistre le calendrier, **alors** il est refusé sur le champ de la première période fautive. |
| CA-9 | **Étant donné** un cas sans séjour, **lorsque** je ventile par spécialité, **alors** il figure dans « Non attribué » sans taux. |
| CA-T | Les médecins, contextes cliniques, codes non traduits, calendriers et taux ventilés d'un tenant sont invisibles d'un autre ; un séjour d'un autre tenant demandé par identifiant donne 404. |

## Conception

### `integration`
- `AnalyseurHl7` lit PV1-7, PV1-10, PV1-17, PV2-3 et DG1 dans une valeur `ContexteCliniqueTransmis` (domaine/valeur) ajoutée à
  `MessageAdt.Visite` ; segments absents : contexte vide. `TraitementAdtGestionnaire` transmet le contexte au port publié
  `EnregistrementParcours` pour A01, A02, A08 (nouvelle opération `completer` pour A08).

### `parcours` (Spring Data JPA, ADR 0009)
- Domaine : valeurs `ContexteClinique` (médecins, spécialité, raison, diagnostic), `CodeSource` (système, code), `MedecinRef`,
  `Diagnostic` ; méthode `Sejour.completerContexte(ContexteClinique)` (règle 1 : fusion champ par champ, séjour clos accepté pour A08 —
  un séjour clos reçoit encore ses corrections administratives) ; entité `Medecin` (répertoire, règle 4) et port `MedecinRepository`.
- Application : vue `ContexteCliniqueVue` dans `AdmissionVue`, `PassageVue` ; requête `ListerSejoursInstallation` (critère
  `CriteresSejours`, gestionnaire, port `SejourLecture` étendu) ; requête `ListerCodesNonTraduits` ; port publié
  **`AttributsSejours`** (ST-16 b) : pour un ensemble de (séjour, moment), unité au moment, spécialité, médecin traitant ; port publié
  `PresenceSejours` étendu de `patientsJoursPar(locataire, installation, periode, axe)` → `Map<String, Long>`.
- Infrastructure : Liquibase `parcours:004-contexte-clinique` (colonnes `medecin_traitant_id`, `medecin_admettant_id`,
  `specialite_systeme`, `specialite_code`, `raison_systeme`, `raison_code`, `diagnostic_code`, `diagnostic_libelle`,
  `diagnostic_systeme` sur `parcours.sejour` ; table `parcours.medecin` (`locataire_id`, `id`, `systeme_source`, `code`, `nom`,
  `prenom`), PK `(locataire_id, id)`, unicité `(locataire_id, systeme_source, code)`, RLS forcée) ; `MedecinJpa`, `MedecinDepot` ;
  SQL de ventilation des patients-jours (CTE sur les mouvements effectifs, comme `CoPresencesSql`).
- Traduction à la lecture : `ValeursCatalogue.resoudre` par code **distinct** de la page (au plus quelques dizaines d'appels, jamais un
  par ligne) ; désignations lues par `DesignationsCatalogues` (`parcours.specialite`, `parcours.raison-admission`).
- API : `GET /api/v1/parcours/sejours?installationId&debut&fin&uniteId&specialite&raison&medecinId&dureeMin&dureeMax&tri&page`
  (`parcours.lire`) ; contexte clinique ajouté à `SejourReponse` ; `GET /api/v1/parcours/codes-non-traduits` (`parcours.administrer`).

### `surveillance`
- Colonne `sejour_id` (facultative) de `surveillance.cas`, Liquibase `surveillance:006-sejour-du-cas` ; `AcquisitionCasGestionnaire`
  rend le séjour avec l'acquisition (règle 8) ; port publié `StatistiquesCas.parSejour(locataire, filtre, etats)` → liste
  (séjour éventuel, début du cas, nombre) — agrégat SQL, jamais un chargement d'agrégats.

### `analytique` (Spring Data JPA)
- Domaine : `AxeVentilation` (énumération fermée, règle 9), service `VentilationTaux` (regroupe numérateurs et dénominateurs par valeur,
  ligne « Non attribué », contrôle de somme, règle 10) ; entité `CalendrierFinancier` (exercices, périodes ; invariant de contiguïté,
  règle 11) ; `StrategieGenerationPeriodes` (stratégies `TREIZE_PERIODES`, `MENSUELLE`), `PeriodeFinanciere`, `Exercice`.
- Application : requête `CalculerIndicateurVentile` (indicateur, installation, période ou exercice, axe) ; commande
  `DefinirCalendrierFinancier` (`@ModificationConfiguration`) ; requête `LireCalendrierFinancier` ; `ExporterResultatGestionnaire`
  accepte l'axe.
- Infrastructure : `CalendrierFinancierJpa`, `PeriodeFinanciereJpa`, `CalendrierFinancierDepot`, Liquibase
  `analytique:00N-calendrier-financier`, RLS forcée ; `ReglesAccesAnalytique` : axe `MEDECIN` contrôlé dans le gestionnaire (permission
  effective lue par `ResolutionPermissions`) puisque la route est commune ; nouvelle permission `analytique.ventiler-medecin`.
- API : `GET /api/v1/analytique/indicateurs/{id}/resultat?axe=…&exercice=…` ; `GET|POST /api/v1/analytique/calendrier-financier`.

### Client
- `parcours/ui/page/PageSejours` (UI-62, menu Patients → « Séjours ») : filtres, tri, pagination ; contexte clinique dans
  `SectionParcours` de la fiche ; section « Codes non traduits » dans les paramètres.
- `analytique` : choix de l'axe dans `SectionTaux`, `TableauVentilation` généralisé (valeur, numérateur, patients-jours, taux) ;
  page « Calendrier financier » (UI-63, menu Configuration) avec modale de génération et de saisie des périodes.
- Maquettes UI-62 et UI-63 dans `07_maquettes_UI/` ; entrées dans `e2e/donnees/ecrans.json` (numéros à confirmer si ST-14 en réserve).
- Démonstration (contexte `demo`) : catalogues `specialite` et `raison-admission` avec correspondances CLINIBASE, trois médecins fictifs,
  exercice 2026-2027 en 13 périodes. Aucune donnée client.

## Sécurité et vie privée
- Diagnostic et raison d'admission : renseignements de santé, mêmes protections que le séjour (RLS, portée des installations, aucune
  trace). Noms des médecins : renseignements personnels de professionnels, visibles des seules personnes autorisées (règle 13).
- Aucun paramètre de filtre ne transporte d'identifiant de patient ; le médecin est désigné par son UUID interne, pas par son code source.

## Tests
- Unitaires : analyse PV1/PV2/DG1 (segments absents, répétitions, champs trop longs), fusion du contexte (règle 1), contiguïté du
  calendrier et stratégies de génération, `VentilationTaux` (somme, « Non attribué », division par zéro), politique de l'axe `MEDECIN`.
- Contrats de port (doublure **et** PostgreSQL) : `AttributsSejours`, `PresenceSejours.patientsJoursPar`, `StatistiquesCas.parSejour`,
  `MedecinRepository`.
- Intégration API (Testcontainers) : réception A01/A02/A08 enrichis, rétroactivité d'une correspondance, liste des séjours (filtres,
  tri, pagination), taux ventilés (CA-5 à CA-9), calendrier (CA-7, CA-8), isolation (CA-T).
- E2E JSON : `st16-sejours.spec.ts` (CA-1, CA-4), `st16-taux-ventiles.spec.ts` (CA-5, CA-7) ; `ecrans.spec.ts` pour UI-62 et UI-63
  (4 largeurs). JMeter `st16` : liste des séjours et taux ventilé sur 2 ans d'historique (volume de Q-05).
- Lots de migration (ADR 0023) rejoués avec ADT enrichis : le contexte clinique de l'historique est chargé (B.7.11).

## Questions client
Q-64 (champs présents dans les ADT), Q-68 (calendrier financier), Q-05 (volume de l'historique, dimensionnement du tir JMeter).
Nouvelle question proposée : faut-il conserver l'**historique des changements de médecin traitant** en cours de séjour pour attribuer un
cas au médecin du moment (H-5) ?

## Bilan ST-16 a (19 novembre 2026, version de base)
- `integration` : `AnalyseurHl7` lit PV1-7 (médecin traitant), PV1-10 (spécialité), PV2-3 (raison d'admission), DG1 de type A, à
  défaut le premier (diagnostic), longueurs bornées ; A01 et A02 complètent le séjour, **A08** aussi (`TRAITE` s'il porte un contexte
  clinique et que le séjour existe, sinon `SANS_EFFET`).
- `parcours` : `ContexteClinique` (fusion champ par champ, règle 1), port publié `EnregistrementParcours.completer`, colonnes du séjour
  (Liquibase `parcours:004-contexte-clinique`), `TraductionCliniqueGestionnaire` (correspondance en vigueur du catalogue désigné
  `parcours.specialite` / `parcours.raison-admission`, une fois par code distinct, rétroactive), liste des séjours d'une installation
  (`GET /api/v1/parcours/sejours` : période ≤ 366 jours, filtres spécialité, médecin, durées, tri admission / durée / spécialité /
  médecin, pagination serveur, `parcours.lire`, installation hors portée → page vide).
- Démonstration : catalogues `specialite` et `raison-admission`, correspondances CLINIBASE, désignés (`referentiel:demo-005`).
- Client : contexte clinique dans le parcours de la fiche (« Non traduit (code) » sans correspondance), page « Séjours » (UI-62).
- Écarts assumés de la version de base : médecin conservé **sur le séjour** (code, nom) et non dans un répertoire distinct ; médecin
  admettant (PV1-17), liste des codes non traduits et permission `parcours.administrer` reportés ; tri par sexe et âge (ST-16 a')
  reporté.

| Porte | Résultat |
|---|---|
| Backend `verify` | 2 600 tests, 0 échec ; couverture agrégée 99,97 % lignes, 97,35 % branches ; seuils par classe atteints ; branches du paquet `integration.domaine.valeur` complétées par `ContexteCliniqueTransmisTest` (`estVide`), confirmées à la prochaine exécution complète |
| Frontend `verifier` | 781 tests ; 100 % lignes, 98,76 % branches ; seuils par fichier atteints |
| E2E `st16-sejours`, `ecrans` (quatre largeurs) | 144/144 |
| Suite E2E complète, PIT, Stryker, JMeter `st16` | **Non exécutés** (cadence : nuit ou fin de semaine) |

## Version de base de ST-16 b (19 novembre 2026) — périmètre et hypothèses
Le client n'ayant pas répondu à Q-64 et Q-68, ST-16 b est livrée en version de base sur les hypothèses suivantes, révisables :
- **Axes livrés** : `INSTALLATION` (existant), `SPECIALITE`, `MEDECIN`, `PERIODE_FINANCIERE`. **`UNITE` reporté (ST-16 b')** : les
  patients-jours par unité exigent la ventilation des mouvements intra-journaliers (convention à confirmer avec le client, Q-68).
- Règle 8 : le cas détecté conserve le séjour du résultat ; le cas déclaré, le séjour en cours à sa date de début (même résolution que
  l'acquisition, ADR 0025). Valeur `SejourRef` dans le `ConstatCas`, figée à la création comme l'acquisition (une correction la garde).
- Clé de ventilation : spécialité = (système, code) source, libellé traduit à la lecture (ADR 0027) ; médecin = code source du médecin
  traitant, libellé = nom reçu (pas de répertoire distinct, voir le bilan ST-16 a).
- Axe `MEDECIN` : la matrice d'accès exige `analytique.ventiler-medecin` pour toute demande portant `axe=MEDECIN` (403 par la chaîne de
  sécurité, aucun contrôle ad hoc) ; la portée de cette permission sur l'installation est vérifiée par le gestionnaire (404 hors portée).
- Calendrier financier : un **exercice** est un agrégat (nom, périodes) ; enregistrement par exercice (création ou remplacement),
  stratégies de génération `TREIZE_PERIODES` (12 périodes de 28 jours, la 13ᵉ jusqu'à la veille du premier jour de l'exercice suivant)
  et `MENSUELLE` ; la génération est une proposition non enregistrée, que l'utilisatrice corrige avant d'enregistrer.
- Axe `PERIODE_FINANCIERE` : une ligne par période (numérateur, patients-jours, taux) et la ligne « Exercice » ; il remplace la période
  saisie par les bornes de l'exercice.
- Exports ventilés reportés (ST-16 b') : l'export reste celui du taux global.

## Bilan ST-16 b (20 novembre 2026, version de base)
- `surveillance` : le cas conserve son séjour (`SejourRef` dans `ConstatCas`, figé à la création comme l'acquisition, Liquibase
  `surveillance:006-sejour-du-cas`) ; cas détecté : séjour du résultat ; cas déclaré : séjour en cours à sa date de début ; agrégat
  `StatistiquesCas.parSejour` (SQL, cas sans séjour regroupés).
- `parcours` : port publié `VentilationSejours` (valeur de l'axe par séjour, patients-jours par valeur, spécialités traduites à la
  lecture une fois par code), vue `AxeSejourVue`.
- `analytique` : agrégat `ExerciceFinancier` (contiguïté, ≤ 366 jours, ≤ 53 périodes ; erreurs sur la première période fautive),
  stratégies `TREIZE_PERIODES` et `MENSUELLE`, Liquibase `analytique:003-calendrier-financier` (RLS forcée, JSONB), journal de
  configuration `analytique.calendrier.definir` ; `VentilationTaux` (union des valeurs, « Non attribué ») ; `AttributionCasGestionnaire`
  et `CalculerIndicateurVentileGestionnaire` ; routes `GET …/indicateurs/{id}/resultat/ventilation`, `GET|POST /analytique/exercices`,
  `GET /analytique/exercices/generation` ; permission `analytique.ventiler-medecin` exigée par la matrice d'accès pour `axe=MEDECIN`.
- Client : « Ventiler par » et exercice dans le taux des rapports, `TableauTauxVentiles` ; page « Calendrier financier » (UI-63, menu
  Configuration PCI) avec modale de proposition et de correction des périodes.
- Écarts assumés : axe `UNITE` et exports ventilés reportés (ST-16 b') ; l'option « Médecin traitant » reste proposée à toute personne
  qui lit les rapports, le serveur refusant (403) sans `analytique.ventiler-medecin` ; plafond de 20 000 séjours non couvert par un
  test (volume) — à vérifier par le tir JMeter `st16`.

| Porte | Résultat |
|---|---|
| Backend `verify` | **Vert** : 2 671 tests, 0 échec ; couverture agrégée 99,96 % lignes, 97,45 % branches ; seuils par classe et 100 % domaine tenus ; OpenAPI régénéré |
| Frontend `verifier` | 802 tests ; 100 % lignes, 98,76 % branches ; seuils par fichier atteints |
| E2E `st16-taux-ventiles`, `ecrans` (quatre largeurs) | 148/148 |
| Suite E2E complète, PIT, Stryker, JMeter `st16` | **Non exécutés** (cadence : nuit ou fin de semaine) |

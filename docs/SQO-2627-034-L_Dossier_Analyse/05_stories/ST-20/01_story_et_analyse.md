# ST-20 — Séjours triés et filtrés selon le sexe et l'âge du patient

| Épopée | Modules | Exigences |
|---|---|---|
| Parcours et rapports | `integration` (ADT), `parcours` (commande, requête), client (`parcours`) | A.7.2 (obligatoire, au dépôt) ; complète A.7.1 et A.4.10 |

## Récit
En tant que conseillère en PCI, je veux trier et filtrer les séjours d'une installation selon le sexe et l'âge du patient, en plus de
la spécialité, du médecin, de la raison d'admission et de la durée, afin de cibler une population (aînés, pédiatrie, une clientèle)
dans mes analyses.

## Validation au regard du besoin
- **A.7.2** : « trier les données selon les caractéristiques des patients (sexe, âge, spécialité, raison d'admission, durée
  d'hospitalisation, etc.) ». La liste des séjours (ST-16 a) couvre déjà spécialité, médecin, raison et durée ; **sexe et âge
  manquaient** (critère ◐, en attente de Q-13 / Q-54).
- Les données démographiques arrivent par l'ADT : PID-7 (naissance) et PID-8 (sexe, code du système source). Le module `patient`
  les conserve pour la fiche (ST-13 bis), mais un module ne lit jamais les tables d'un autre (règle 5) ; un filtre par une liste
  d'identifiants de patients ne tiendrait pas à l'échelle régionale. Le séjour porte donc son **profil à l'admission** (ADR 0032).

## Hypothèses (à confirmer : Q-13, Q-54, Q-76)
| ID | Hypothèse |
|---|---|
| H-1 | L'âge utile est l'**âge à l'admission**, en années révolues ; c'est la convention des indicateurs de surveillance. |
| H-2 | Le sexe est le **code reçu** du système d'admission (PID-8 : F, M, X, U…), comme la spécialité et le médecin ; sa traduction par le catalogue des sexes (ST-13 bis) reste à la fiche. |
| H-3 | Seul l'**âge** est conservé sur le séjour, jamais la date de naissance (principe de nécessité, CT-10.15.03 a). |
| H-4 | Un séjour sans naissance ou sans sexe transmis est exclu de tout filtre portant sur ce critère, et listé sans filtre. |

## Règles vérifiables
1. À l'admission (A01), le séjour reçoit le sexe transmis et l'âge en années révolues à la date d'admission ; une naissance
   postérieure à l'admission ou de plus de 150 ans donne un âge inconnu.
2. Filtres facultatifs : code de sexe (égalité), âge minimal et maximal (bornes incluses, 0 à 150, minimum ≤ maximum ; refus sur le
   champ sinon) ; tri `age` / `-age`, séjours sans âge en dernier.
3. La liste affiche l'âge et le code de sexe de chaque séjour ; aucun nom, aucune date de naissance.
4. Permission `parcours.lire` ; tenant du jeton seulement (RLS) ; installation d'un autre tenant : liste vide.

## Critères d'acceptation
| ID | Critère |
|---|---|
| CA-1 | **Étant donné** une patiente née le 1940-05-10 admise le 2026-10-05, **alors** son séjour porte l'âge 86 et le sexe « F ». |
| CA-2 | **Étant donné** deux séjours (86 ans F, 34 ans M), **lorsque** la liste est filtrée sur l'âge minimal 65, **alors** seul le premier figure ; sur le sexe « M », seul le second. |
| CA-3 | **Étant donné** un âge minimal supérieur au maximal ou hors 0 à 150, **alors** la demande est refusée sur le champ fautif. |
| CA-4 | Le tri par âge décroissant place le séjour de 86 ans avant celui de 34 ans. |
| CA-T | Les séjours d'un autre tenant ne figurent jamais. |

## Conception
- Domaine : valeur `ProfilAdmission` (sexe `Optional<CodeSource>`, âge `Optional<Integer>`), fabrique `aLAdmission(sexe, naissance,
  moment)` ; `Sejour` porte son profil (`profil()`, fixé à l'admission).
- Application : `AdmissionVue` reçoit `Profil` (sexe, naissance) — constructeur à cinq composantes conservé (profil inconnu) ;
  `CriteresSejours.Filtres` reçoit `sexe`, `ageMinimal`, `ageMaximal` ; `ChampTriSejour.AGE`.
- Infrastructure : colonnes `sexe_systeme`, `sexe_code`, `age_admission` (changeset `parcours:006-profil-admission`), filtres SQL
  paramétrés.
- API : `GET /api/v1/parcours/sejours?…&sexe&ageMin&ageMax&tri=age` ; réponse `profil { sexe, age }`.
- Intégration : l'ADT A01 transmet PID-7 et PID-8 avec l'admission.
- Client : champs « Code de sexe », « Âge minimal », « Âge maximal », tri par âge, colonnes Âge et Sexe (UI-41 mise à jour).

## Sécurité (OWASP API 2023)
- API1 : tenant du jeton, RLS ; API3 : ni nom ni naissance exposés, l'âge seul ; API4 : âges bornés, code de sexe borné à 20
  caractères, page ≤ 100 ; requêtes paramétrées.

## Tests
Domaine (`ProfilAdmission` : bornes, naissance future), application (admission, validation des filtres), intégration PostgreSQL (CA-1
à CA-4, CA-T), contrôleur, client (page, passerelle), E2E `st20-sejours-profil`, BDD `04-parcours-patients`.

# ADR 0027 — Contexte clinique du séjour en codes source traduits à la lecture ; cas rattaché à son séjour pour les taux ventilés

- **Statut :** Accepté (mis en œuvre par ST-16 a et ST-16 b) · **Date :** 2026-11-19, révisé le 2026-11-20 · **Story :** [ST-16](../SQO-2627-034-L_Dossier_Analyse/05_stories/ST-16/01_story_et_analyse.md)

## Contexte
B.7.11, A.1.5, A.1.8, A.7.1 et A.7.2 exigent que le séjour porte médecin, spécialité, diagnostic et raison d'admission, et que les taux
d'incidence se calculent par médecin, service, unité et période financière. Trois contraintes :
- l'historique ADT de deux ans (B.7.11) est chargé par lots HL7 rejoués (ADR 0023) **avant** que le tenant ait fini ses correspondances ;
- la précédente décision sur un code reçu (sexe, ST-13 bis) traduit le code **à la réception** et met le message en exception s'il n'a
  pas de correspondance : appliquée à la spécialité, elle bloquerait les admissions, donc les alertes à l'admission des porteurs (ST-05) ;
- le cas (module `surveillance`) ne connaît que son installation ; le parcours (module `parcours`) connaît médecin, unité et
  patients-jours. Aucun module ne lit les tables d'un autre.

## Options
### Traduction des codes reçus
1. **Traduire à la réception, exception sans correspondance** (comme le sexe) : cohérent, mais bloque l'admission et oblige à rejouer
   l'historique après chaque correspondance ajoutée.
2. Traduire à la réception, valeur vide sans correspondance : n'est pas bloquant, mais l'information est perdue ; rejouer les lots.
3. **Conserver (système source, code) et traduire à la lecture** par la correspondance en vigueur : non bloquant, rétroactif.

### Attribution des cas pour les taux ventilés
A. **Photographier sur le cas** médecin, spécialité et unité à sa création (comme l'acquisition, ADR 0025) : requêtes simples, mais
   données cliniques dupliquées dans `surveillance`, figées si un A08 corrige le médecin après la création du cas.
B. **Conserver l'identifiant du séjour sur le cas** et demander au parcours, par un port publié, les attributs des séjours concernés au
   moment du calcul ; regrouper dans `analytique`.
C. Requête SQL joignant `surveillance.cas` et `parcours.sejour` : interdit (isolation des modules, règle 5).

## Décision
**Option 3** et **option B**.
- Le séjour conserve la spécialité et la raison d'admission en (système source, code) ; le libellé est résolu à la lecture par
  `ValeursCatalogue.resoudre` sur le catalogue désigné (`parcours.specialite`, `parcours.raison-admission`), **une fois par code distinct**
  d'une page ou d'un calcul. Un code sans correspondance s'affiche « Non traduit (code) » et alimente la liste des codes non traduits.
- Le diagnostic est conservé tel que reçu (code, libellé, système de codage) : la CIM-10-CA n'est pas un catalogue que le tenant peut
  maintenir ; s'il le faut, un catalogue désigné s'ajoutera par le même mécanisme de traduction à la lecture.
- Le médecin est une entité du parcours (répertoire alimenté par la réception, clé système source + code).
- Le cas conserve `sejour_id` (déjà résolu pour l'acquisition). `analytique` obtient de `surveillance` les comptes par séjour
  (`StatistiquesCas.parSejour`) et de `parcours` les attributs des séjours (`AttributsSejours`) et les patients-jours par valeur
  (`PresenceSejours.patientsJoursPar`), puis regroupe (`VentilationTaux`).
- Les axes de ventilation sont des stratégies fermées du code ; les valeurs (spécialités, raisons, médecins, périodes financières) sont
  des données du tenant.

## Conséquences
- (+) Aucune admission bloquée par une correspondance manquante ; une correspondance ajoutée corrige l'historique sans rejeu (B.7.11).
- (+) Un A08 qui corrige le médecin corrige aussi les taux déjà calculés ; aucune donnée clinique dupliquée hors du parcours.
- (+) Ajouter un axe (ex. raison d'admission) revient à ajouter une stratégie et une colonne lue par `AttributsSejours` (OCP).
- (−) Les libellés ne sont pas filtrables en SQL : un filtre par spécialité se traduit d'abord en ensemble de codes source (correspondances
  inverses), puis s'applique en base.
- (−) Le regroupement se fait en mémoire dans `analytique` : borné par la période (≤ 366 jours) et par un plafond de séjours distincts
  (20 000, refus explicite au-delà) ; à mesurer par le tir JMeter `st16` sur le volume de Q-05.
- (−) Les cas créés avant ST-16 restent « Non attribué » ; une reprise exigerait une commande d'administration inter-modules (non prévue).
- (−) Le médecin d'un séjour est le dernier reçu (pas d'historique des changements) : limite consignée (ST-16, H-5).

## Mise en œuvre (20 novembre 2026)
- Le port publié s'appelle `VentilationSejours` (`valeurs`, `patientsJours`) et regroupe `AttributsSejours` et
  `PresenceSejours.patientsJoursPar` ; l'axe y est une vue `AxeSejourVue` (record à valeurs connues : une énumération ne peut pas être
  une vue publiée, règle de résidence).
- Le médecin n'a pas de répertoire distinct : code et nom reçus sont conservés sur le séjour (version de base) ; la clé de ventilation
  est (système source, code).
- `analytique` combine le taux global de ST-08 (`CalculerIndicateurGestionnaire.traiter`) et `AttributionCasGestionnaire` ; l'axe
  `MEDECIN` est protégé dans la matrice d'accès par un sélecteur sur le paramètre `axe` (`analytique.ventiler-medecin` en plus de
  `analytique.lire`), la portée de l'installation étant vérifiée par le gestionnaire.
- Axe `UNITE` et exports ventilés reportés (ST-16 b').

# Exigences fonctionnelles A sans E2E au 8 décembre 2026 — scénarios ajoutés

**Démarche.** Chaque critère de la section A de l'[annexe 7.00](../../docs/SQO-2627-034-L_Dossier_Analyse/00_sources/07_criteres_de_conformite.md)
(49 critères, A.1.1 à A.7.7) a été rapproché des spécifications Playwright. Sept critères n'étaient prouvés que par un scénario BDD ou
par la documentation. Ils reçoivent les scénarios ci-dessous :

| Critère | Exigence | Avant | Spécification · données |
|---|---|---|---|
| A.4.1 | Comptabiliser les patients colonisés ou infectés par un organisme résistant | BDD `02-indicateurs` seulement | `a41-organismes-resistants` · `a41-organismes-resistants.json` |
| A.4.4 | Nombre total et taux des organismes multirésistants | BDD seulement | idem |
| A.4.9 | Taux d'infections dus aux organismes résistants et multirésistants | BDD seulement | idem |
| A.5.2 | Adapter les règles de surveillance aux normes de l'organisme | BDD `01-surveillance` seulement | `a52-revision-definition` · `a52-revision-definition.json` |
| A.3.4 | Cadre de référence : définitions versionnées, révisables par l'organisme | documentation | idem |
| A.3.1 | Normes et nomenclature SPIN | documentation | `a31-nomenclature-spin` · `a31-nomenclature-spin.json` |
| A.5.3 | Exemples concrets de règles de surveillance | documentation | idem |

A.3.5 (version publiée pour une date d'effet future) était déjà prouvé par `ef019-regles` depuis ST-62
([exigences-st62.md](exigences-st62.md)) ; seule la grille ne le disait pas encore.

**Matrice.** [`e2e/donnees/exigences-fonctionnelles.json`](../donnees/exigences-fonctionnelles.json) relie chacun des 49 critères à
ses spécifications et à ses fiches. `a00-exigences-fonctionnelles.spec.ts` la contrôle à chaque tir :
- chaque critère de l'annexe y figure ;
- chaque spécification nommée existe et cite l'identifiant du critère, dans un titre, un commentaire ou ses données ;
- chaque fiche nommée existe.

Un critère ajouté à l'annexe par un addenda fait donc échouer la suite tant qu'il n'est pas prouvé. Exécution par critère :
`outils/tests.sh e2e:exigences A.4.1`.

Chaque scénario s'exécute aux quatre largeurs (390, 768, 1280, 1680 px), avec `verifierConformite` (axe-core, mise en page,
collisions) sur chaque écran traversé. Les données viennent des JSON, validés au chargement par `e2e/src/donnees.ts`.

## 1. A.4.1, A.4.4, A.4.9 — organismes résistants comptés et rapportés

**Spécification** `a41-organismes-resistants.spec.ts` · **données** `a41-organismes-resistants.json`.

**État partagé.** Le numérateur d'un indicateur compte tous les cas du programme dans l'installation. Chaque test a donc sa propre
installation fixe par largeur (`E2E-BMR-<LARGEUR>-TOUS`, `…-CONFIRMES`). Le numérateur attendu est celui que l'API rend avant le tir,
augmenté des cas déclarés. Indicateurs et patients sont uniques à chaque tir.

```gherkin
# language: fr
Fonctionnalité: Organismes résistants comptés et rapportés

  Contexte:
    Étant donné le programme « SARM » (organisme résistant) dans le catalogue désigné des programmes
    Et une installation propre à la largeur, avec son unité d'urgence et son connecteur ADT

  Scénario: Chaque patient porteur d'un organisme résistant est compté, avec le taux de la période (A.4.1, A.4.4)
    Étant donné un indicateur « Patients porteurs de SARM » rapporté aux patients-jours, pour 1 000, sur tous les états
    Et son numérateur N lu sur l'installation pour les 30 derniers jours
    Et deux patients fictifs admis il y a 5 jours, chacun avec un cas SARM déclaré il y a 2 jours
    Lorsque l'utilisatrice calcule le taux de l'indicateur dans l'écran Rapports, pour l'installation et la période
    Alors le numérateur affiché vaut N + 2
    Et le résultat est un taux « … pour 1000 »

  Scénario: Restreint à l'état confirmé, le taux ne compte que les infections confirmées (A.4.9)
    Étant donné le workflow des cas de ST-02 (À valider → Confirmé | Exclu)
    Et un indicateur « Infections confirmées à SARM » restreint à l'état « Confirmé »
    Et son numérateur N lu sur l'installation pour les 30 derniers jours
    Et deux patients porteurs déclarés, dont un seul confirmé par une décision
    Lorsque l'utilisatrice calcule le taux de l'indicateur dans l'écran Rapports
    Alors le numérateur affiché vaut N + 1
```

## 2. A.5.2, A.3.4 — règle adaptée aux normes de l'organisme

**Spécification** `a52-revision-definition.spec.ts` · **données** `a52-revision-definition.json`.

**État partagé.** Le moteur n'évalue que 200 définitions publiées, triées par code. Le scénario utilise donc une définition fixe par
largeur (`e2e-revision-<largeur>`), sur un organisme dédié (`SARM-A52`) : aucune autre spécification n'en reçoit de cas.

Une date d'effet doit suivre la précédente. Chaque tir publie donc ses deux versions à des dates passées, au lendemain de la dernière
date publiée (à partir du 2001-01-01). La plus récente reste ainsi celle qui s'applique, et le scénario se rejoue sans fin.

```gherkin
# language: fr
Fonctionnalité: Une règle de surveillance s'adapte aux normes de l'organisme

  Contexte:
    Étant donné une définition « SARM (E2E, règle adaptée à l'organisme) » dont la version en vigueur exige un délai de 48 heures
      depuis l'admission, rédigée par l'administratrice et publiée par l'approbateur
    Et un premier patient fictif admis il y a 6 jours, dont le laboratoire transmet un SARM prélevé 72 heures après l'admission
    Et la version en vigueur a fait naître un cas candidat pour ce patient

  Scénario: La version adaptée, publiée par une autre personne, remplace la précédente
    Étant donné l'administratrice qui rédige à l'écran une nouvelle version exigeant 96 heures (norme de l'organisme)
    Et l'approbateur qui l'approuve et la publie à l'écran, avec sa date d'effet
    Lorsque le laboratoire transmet le même résultat pour un second patient, prélevé 72 heures après son admission
    Alors aucun cas de cette définition n'est créé pour ce patient
    Et la liste des définitions affiche « Version N en vigueur depuis le <date d'effet> »
```

L'organisme modifie sa règle de bout en bout, à l'écran, sans intervention de l'éditeur : c'est A.5.2. La définition est versionnée,
révisée et approuvée par deux personnes distinctes, ce qui répond à A.3.4 (suivre le cadre de référence et ses mises à jour).

## 3. A.3.1, A.5.3 — nomenclature SPIN et exemples concrets de règles

**Spécification** `a31-nomenclature-spin.spec.ts` · **données** `a31-nomenclature-spin.json`.

**État partagé.** Une organisation neuve est inscrite à chaque tir, comme pour ST-31 : le jeu de référence n'y a jamais été importé.

```gherkin
# language: fr
Fonctionnalité: Nomenclature SPIN et exemples de règles

  Contexte:
    Étant donné une organisation neuve, dont l'utilisatrice a un rôle de surveillance
    Et son catalogue des programmes à la nomenclature SPIN (BACTERIEMIES, DACD, BMR), désigné
    Et ses catalogues du laboratoire portant les codes SARM, CDIFF, ERV et HEMOCULTURE

  Scénario: Le jeu de référence se traduit dans la nomenclature de l'organisation et s'importe en brouillons
    Étant donné l'écran des définitions de surveillance, qui propose « Importer 3 définitions en brouillons »
    Lorsque l'utilisatrice confirme l'import
    Alors chacun des trois exemples figure dans la liste des définitions, avec le code de son programme SPIN :
      | définition                    | programme    |
      | bacteriemie-sarm-nosocomiale  | BACTERIEMIES |
      | dacd-nosocomiale              | DACD         |
      | colonisation-erv              | BMR          |
    Et chacun est un brouillon : « Aucune version publiée · brouillon 1 »
```

Le jeu d'exemple porte des codes de travail, en attendant la transcription de la nomenclature SPIN officielle validée par un
conseiller PCI (Q-07, ADR 0045). Le scénario prouve le mécanisme, pas le contenu réglementaire.

## Restent hors E2E

Aucun critère de la section A. Les sections B (techniques) et C ne sont pas couvertes par cette matrice.

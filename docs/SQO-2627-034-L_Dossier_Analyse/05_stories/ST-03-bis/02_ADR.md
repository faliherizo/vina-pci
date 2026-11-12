# ST-03 bis — Décision d'architecture

**Décision :** les expositions et les dénominateurs forment un **module `exposition`** distinct ; `surveillance` lit les
expositions du patient par un port publié (`RepertoireExpositions`) pour le critère `EXPOSITION` ; `parcours` publie les
patients-jours (`PresenceSejours`), calculés par agrégat SQL borné.

## Options
1. Expositions dans `surveillance` (MCD global). Écartée : le module porte déjà définitions, évaluations, cas et workflow ; les
   expositions ont leur propre cycle (saisie, retrait, future interface GIC / Renal insight) et servent aussi ST-08 (taux).
2. **Module `exposition`**, dépendances `surveillance → exposition → parcours` (sans cycle). Retenue.
3. Dénominateurs calculés par ST-08 directement dans les tables des autres modules. Écartée : un module n'accède jamais aux tables
   d'un autre.

## Décision
Option 2. Le mode de dénombrement (`JOURS`, `EVENEMENTS`) est une **stratégie fermée du code** ; l'association d'un type à un
mode est une donnée du tenant. Convention de dénombrement unique (jour de début compté, jour de fin non compté) pour les
patients-jours et les jours-exposition, consignée dans la fiche (règle 4) et à confirmer avec Santé Québec Outaouais (Q-01).

## Conséquences
- (+) Le MCD global est mis à jour : EXPOSITION et PARAMETRES_EXPOSITION relèvent du module `exposition`.
- (+) ST-08 lira les dénominateurs par le port publié du module, sans toucher aux tables.
- (−) Le critère `EXPOSITION` lit au plus 200 expositions du patient antérieures au prélèvement : au-delà, les plus anciennes
  sont ignorées (borne documentée).
- (−) Les interventions et séances arrivent par saisie tant que Q-04 n'est pas tranchée.

## Statut
Accepté — 12 novembre 2026.

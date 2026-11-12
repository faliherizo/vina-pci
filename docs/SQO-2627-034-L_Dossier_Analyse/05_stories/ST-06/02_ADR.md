# ST-06 — Décision d'architecture

**Décision :** l'éclosion est un **agrégat séparé** du module `eclosion`, liée en plusieurs-à-plusieurs aux cas de
`surveillance` par des **rattachements** justifiés ; les cas sont lus par un port publié, jamais par les tables de
`surveillance` ; le signal de regroupement est **calculé à la lecture**, jamais matérialisé.

## Options
1. Statut « éclosion » porté par le cas (`surveillance`). Rejeté : un cas peut appartenir à plusieurs éclosions (MCD), et
   l'éclosion porte ses propres lieux, mesures et clôture (règle 1).
2. **Agrégat `Eclosion` dans un module `eclosion`** (rattachements, lieux, mesures, clôture), cas lus par le port publié
   `ObservationCas` de `surveillance` (types neutres). Retenu.
3. Signal de regroupement matérialisé par une tâche planifiée (table de signaux). Rejeté pour ST-06 : aucune file à purger ni
   ordonnanceur à exploiter ; la notification d'un signal relève de MT-08 (canaux).

## Décision
Option 2.
- Le port `ObservationCas` est distinct de `RepertoireCas` (ST-05) : interfaces étroites (ISP), chacune bornée dans sa requête
  (cas d'une éclosion : ses rattachements ; cas récents : fenêtre ≤ 14 jours, 2 000 cas au plus, les plus récents).
- Le signal (`DetecteurRegroupements`, service de domaine pur) compte par programme et installation les cas non rattachés dont
  la date de début tombe dans la fenêtre ; les seuils sont des données du tenant (ADR 0005).
- La clôture relit la date de début des cas rattachés au moment de clôturer (un cas déclaré peut être corrigé avant décision).
- Cycle de vie ouverte → clôturée ; les étapes configurables attendent MT-06.
- Version de l'agrégat vérifiée sous verrou de ligne à chaque écriture (409), comme pour les cas (ST-02).

## Conséquences
- (+) Aucune dépendance de `surveillance` vers `eclosion` ; aucune table partagée ; RLS forcée sur les quatre tables.
- (+) Ligne du temps et courbe épidémique calculées depuis les rattachements, sans copie des cas.
- (−) Le signal se calcule par installation tant que le cas ne porte pas l'unité (ST-03 bis) ; au-delà de 2 000 cas récents
  dans la fenêtre, les plus anciens sont ignorés (borne documentée, à mesurer par `perf/plans/st06.jmx`).
- (−) Un signal n'est vu qu'en ouvrant le registre : sa notification proactive relève de MT-08.

## Statut
Accepté — 12 novembre 2026.

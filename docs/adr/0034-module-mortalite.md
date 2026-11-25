# ADR 0034 — Décès du patient : module `mortalite` et rapport croisé par ports publiés

- **Statut :** Accepté (24 novembre 2026, hypothèses en attente de Q-74, Q-13) · **Story :** [ST-22](../SQO-2627-034-L_Dossier_Analyse/05_stories/ST-22/01_story_et_analyse.md)

## Contexte
A.4.6 et A.4.8 (souhaitables) demandent la mortalité liée aux infections nosocomiales et un rapport incluant la cause du décès, le
statut de porteur et le diagnostic, filtrable par installation. Le décès n'existe aujourd'hui que comme événement de formulaire
(ST-19), sans lien avec les portages (module `alerte`) ni avec les cas (module `surveillance`). La source du décès (ADT ou saisie) et
la distinction attribuable / toutes causes ne sont pas confirmées (Q-74).

## Options
1. **Module `mortalite`** : agrégat `Deces` (installation, date, cause, imputabilité, déclaration, retrait) ; le rapport croise les
   portages et les cas par des **ports publiés** de `alerte` et `surveillance`.
2. **Date de décès sur le patient** (module `patient`) et rapport dans `analytique`.
3. **Formulaire d'événement « Décès »** (ST-19) et rapport des événements enrichi.

## Décision
**Option 1.** Le décès a son propre cycle de vie (déclaration, correction, future provenance ADT) et ses propres permissions ; un
module dédié garde `patient` centré sur l'identité (ADR 0006) et respecte l'isolation (ports publiés, vues neutres). L'option 2 mêle
un fait clinique à l'identité et à son chiffrement ; l'option 3 laisse la cause et l'imputabilité en champs libres du tenant, sans
lien vérifiable avec les cas ni les portages, ce qui rend A.4.6 incalculable.

## Conséquences
- Un 24ᵉ module : il entre dans la liste des modules (CLAUDE.md), dans les règles ArchUnit et dans le changelog maître.
- La fenêtre de 30 jours entre le début d'un cas et le décès est une constante du service `LienInfection` ; si le client la veut
  configurable, elle deviendra un paramètre du tenant sans changer les ports.
- L'imputabilité est un énuméré de domaine (attribuable, contributive, non liée, indéterminée) : c'est une classification de la
  revue de mortalité, pas une liste de référence du tenant (ADR 0005). Une cause codifiée (CIM-10) remplacerait le texte libre.
- Le rapport charge au plus 5 000 décès par demande pour calculer des totaux exacts sur la période ; au-delà, la demande est refusée.
- L'alimentation par l'ADT (PID-29, PID-30) ajoutera une provenance « interface » sans changer l'agrégat.

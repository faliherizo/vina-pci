# ADR 0053 — Origine « reprise » du cas de surveillance : un cas historique, dans son état, sans décision ni événement

- **Statut :** Accepté (5 décembre 2026), sous réserve des réponses à Q-104 et Q-105 · **Story :** [ST-49](../SQO-2627-034-L_Dossier_Analyse/05_stories/ST-49/01_story_et_analyse.md)
- **S'appuie sur :** [ADR 0050](0050-reprise-du-systeme-maison-par-gabarit.md) (reprise par ports publiés),
  [ADR 0005](0005-configuration-dynamique-par-catalogues.md) (états du tenant), [ADR 0025](0025-contacts-suivis-comme-portages.md)
  et [ADR 0027](0027-contexte-clinique-du-sejour-et-rattachement-des-cas.md) (acquisition et séjour fixés à la création), [ADR 0039](0039-persistance-portable-entre-sgbd.md)
  (schéma portable)

## Contexte
ST-49 reprend les cas de surveillance du système maison pour que les taux (ST-08) et l'historique du patient soient continus après
la mise en service. Jusqu'ici, un cas naît de deux façons (`OrigineCas`, scellée) : **détecté** par une définition publiée, ou
**déclaré** par une personne. Un cas déclaré naît dans l'état initial du workflow du tenant, se corrige tant qu'aucune décision
n'est prise (règle 8 de ST-02), et chaque décision publie `CasDecide`, que le module `transmission` écoute pour préparer l'envoi à
SI-SPIN (ST-21).

Un cas du système maison est **historique** : il a déjà été décidé (confirmé, exclu…) et, le cas échéant, déjà transmis par
l'ancien système. Le reprendre comme un cas déclaré aurait trois effets indus :
1. il entrerait dans la file des cas à décider, dans l'état initial ;
2. sa décision, rejouée pour atteindre l'état du système maison, publierait `CasDecide`, puis une **nouvelle transmission** à
   SI-SPIN, un doublon chez le destinataire ;
3. il se confondrait, dans le registre et dans la preuve, avec un cas déclaré à la main par le pilote.

## Options
1. **Déclaration au nom du pilote, puis décision rejouée.** Aucun changement de modèle, mais les effets 1 à 3 ci-dessus. Écartée.
2. **Déclaration au nom du pilote, état posé directement.** Évite les effets 1 et 2, mais pas le 3 : on ne distingue plus un cas
   repris d'un cas déclaré. Aucune trace sur le cas ne relie la donnée à la reprise. Il faudrait aussi contourner la règle 8 : un
   cas déclaré sans décision se corrige. Écartée.
3. **Troisième origine `Reprise`, fabrique dédiée.** Retenue.
4. **Table d'historique séparée** (`surveillance.cas_repris`), hors du registre des cas. Aucun effet, mais les cas repris
   n'entreraient ni dans les taux, ni dans le registre, ni dans la fiche du patient, ni dans les signaux de regroupement : chaque
   lecture devrait unir deux sources, et une décision ultérieure sur un cas repris serait impossible. Écartée.

## Décision
- `OrigineCas` reçoit une troisième variante, **`Reprise(pilote, systeme)`** : le sujet du pilote qui signe la reprise et le système
  source déclaré dans les correspondances, au plus 30 caractères. Le cadre de reprise d'`integration` le contrôle, et
  `surveillance` le borne aussi lui-même avant d'écrire `repris_de` (`surveillance.reprise.systeme-source-invalide`) : le
  module ne se fie pas à l'appelant de son port.
- **`Cas.reprendre`**, qui reçoit un `Cas.Historique` (état et origine reprise), crée le cas **dans l'état historique** traduit du système maison (catalogue des états désigné par le tenant,
  correspondances MT-04), en **version 0** et **sans décision** consignée. L'état traduit n'a pas à être **en vigueur** aujourd'hui :
  la correspondance suffit, car un état retiré du catalogue depuis reste l'état que le cas avait dans le système maison (même
  principe que l'installation fermée depuis). La décision a été prise dans le système maison ; la
  plateforme n'en invente pas.
- Le port publié `surveillance.RepriseDeCas` (ADR 0050) n'a **aucun publicateur d'événements** parmi ses dépendances. La reprise
  ne publie donc rien, ni `CasDecide` ni autre chose, et ne prépare aucune transmission. Le test d'intégration de l'adaptateur
  l'établit sur PostgreSQL : aucun événement enregistré, aucune ligne de `transmission.transmission`.
- **Non corrigeable** : la règle 8 reste « seul un cas *déclaré* sans décision se corrige ». Un cas repris corrige sa source, puis
  se reprend.
- **Décisions ultérieures** : un cas repris reste un cas. Une personne peut le faire passer, par une transition permise du workflow,
  à un autre état. Cette décision-là est un acte nouveau : elle est consignée, publie `CasDecide` et suit la transmission ordinaire.
- **Acquisition et séjour** : calculés comme pour un cas déclaré (séjour en cours au début, seuil du tenant), une seule règle
  avant et après la mise en service (ADR 0025, ADR 0027).
- **Persistance** : `surveillance.cas` reçoit la colonne `repris_de` (système source) ; un cas repris porte aussi `declare_par`
  (le pilote). La contrainte `cas_origine_ck` est recréée dans le changeset `surveillance:007-cas-repris` : un cas détecté n'a ni
  auteur ni système repris, un cas déclaré ou repris n'a ni définition, ni version, ni résultat. SQL portable (ADR 0039).
- **Lecture** : `CasVue.Origine#reprisDe` et `CasReponse#reprisDe` (champ facultatif ajouté ; aucune opération ne change). Le
  client affiche « Repris de <système> » au lieu de « Déclaré par ».

## Conséquences
- (+) Les taux et l'historique du patient sont continus. Un cas repris se reconnaît partout (registre, preuve, extraction) et ne
  déclenche ni file de travail ni transmission.
- (+) Les invariants restent dans `surveillance` ; `integration` ne voit que le port publié et ses vues neutres.
- (−) `OrigineCas` étant scellée, chaque `switch` sur l'origine doit traiter la variante. Le compilateur les signale
  (`CasJpa`, `CasPersistanceMappeur`).
- (−) L'état historique d'un cas repris n'a pas de décision pour l'expliquer : l'historique des décisions de ce cas commence à la
  mise en service. Les décisions intermédiaires du système maison ne sont pas reprises (question au client, Q-104).
- (−) Le **rollback** de `surveillance:007-cas-repris` supprime la colonne `repris_de` et rétablit l'ancienne contrainte, que les
  cas repris respectent (`declare_par` présent). Il ne détruit aucun cas, mais les cas repris deviennent alors des cas déclarés
  par le pilote : la provenance est perdue. Il faut l'exporter avant un retour arrière en production.
- (−) **Doublon concurrent** : le doublon se décide par une lecture (`CasRepository#existe`) suivie d'une écriture, sans contrainte
  d'unicité. Une contrainte `(locataire_id, patient_id, programme_id, debut)` n'est pas possible : un cas détecté et un cas déclaré
  du même patient, du même programme et du même début peuvent coexister légitimement. Deux reprises du même fichier lancées en même
  temps pourraient donc créer le même cas deux fois. Le risque est accepté : la reprise est un acte de mise en service d'un pilote
  unique, signé et consigné ; un doublon ainsi créé se repère au registre (même origine, même système, même début).
- (−) Les cas repris récents entrent dans la fenêtre des signaux de regroupement (ST-06), qui sont calculés à la lecture. C'est
  voulu : ce sont de vrais cas. Aucune alerte n'est pour autant émise par la reprise.

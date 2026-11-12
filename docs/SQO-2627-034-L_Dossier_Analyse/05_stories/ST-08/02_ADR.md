# ST-08 — Décision d'architecture

**Décision :** module `analytique` en **projections de lecture** (CQRS, [ADR 0003](../../../adr/0003-cqrs-sans-event-sourcing.md)) :
seuls les indicateurs (formules du tenant) y sont persistés ; numérateurs, dénominateurs, courbes et listes sont des **agrégats
SQL** exposés par des ports publiés des modules propriétaires. Exports par **Apache POI** (XLSX, DOCX, PPTX) et CSV, chaque
format étant une stratégie enregistrée.

## Options
1. Tables de projection alimentées par événements (matérialisation). Écartée pour ST-08 : volumes régionaux modestes, agrégats
   indexés suffisants ; à reconsidérer si les SLO (`perf/plans/st08.jmx`) ne sont pas tenus.
2. **Agrégats SQL à la lecture par ports publiés** (`StatistiquesCas`, `RepertoireDenominateurs`, `IdentitesPatients`). Retenue.
3. Exports : génération côté client (SheetJS, docx.js). Écartée : la dé-identification et la journalisation doivent être faites
   par le serveur avant toute divulgation.
4. Bibliothèque d'export : **Apache POI 5** (licence Apache 2.0, un seul fournisseur pour les trois formats Office) ; docx4j
   (AGPL pour certaines parties) et Aspose (commercial) écartés.

## Conséquences
- (+) Aucune donnée dupliquée ; un indicateur reflète l'état courant des cas, décisions comprises.
- (+) Ajouter un format = ajouter une stratégie `FormatExport` (OCP), sans toucher aux gestionnaires.
- (−) Le calcul suit la charge transactionnelle ; borne de période (366 jours) et index dédiés (`cas_programme_debut_ix`).
- (−) Apache POI alourdit l'image de l'API (~15 Mo) ; dépendance auditée comme les autres.

## Statut
Accepté — 12 novembre 2026.

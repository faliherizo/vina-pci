# Méthode — un récit à la fois

Chaque récit (story) est traité seul, de bout en bout. Les fiches vivent dans
[`SQO-2627-034-L_Dossier_Analyse/05_stories/`](../SQO-2627-034-L_Dossier_Analyse/05_stories/00_backlog.md) : `01_story_et_analyse.md`,
`02_ADR.md`, `03_MCD.md`, `04_sequence.md`.

1. **Analyse** — critères d'acceptation transformés en règles vérifiables ; existant exploré.
2. **Étude** — options ; ADR dans [`docs/adr/`](../adr/README.md) si la décision est structurante.
3. **Conception** — séquence (nominal + erreurs), MCD local, contrat d'API, classes par paquet ([guide](../architecture/06-guide-ddd-clean-cqrs.md)), maquette.
4. **Grille OWASP** — API Security Top 10 (2023), ASVS niveau 2, Top 10 : chaque risque *applicable* (contrôle + test) ou *non applicable* (justification).
5. **Plan de tests** — un test AAA par critère, test de contrat par nouveau port, test d'isolation entre tenants.
6. **Implémentation** — fiche écrite avant la première ligne de code.
7. **Validation** — chiffres réels des portes ; revue par le sous-agent `gardien-architecture` ; statut du récit.

## Grille OWASP — ST-13 (exemple rempli)

| Risque | Statut | Contrôle | Test |
|---|---|---|---|
| API1 Autorisation au niveau objet | Applicable | Tenant du jeton, RLS, 404 hors tenant | `doitIsolerLaFicheDUnAutreTenant`, `doitIsolerLeDemasquageDUnAutreTenant` |
| API2 Authentification | Applicable | Jeton signé, tenant obligatoire | `SecuriteTest` |
| API3 Propriétés | Applicable | DTO explicites ; valeur jamais rendue hors démasquage | `doitAfficherLaFicheAvecLeNasMasque…` |
| API4 Ressources | Applicable | Pagination ≤ 100, référentiel ≤ 200, longueurs bornées, motif regex borné | `PaginationTest`, `PolitiquesValidationTest` |
| API5 Autorisation par fonction | Applicable | Permission distincte de démasquage, `denyAll` par défaut | `doitRefuserLeDemasquageSansLaPermission…`, `doitRefuserToutRouteNonDeclaree` |
| API6 Flux sensibles | Applicable | Motif exigé, consultation journalisée | `doitDemasquerAvecUnMotifEtConsignerLaConsultation` |
| API8 Configuration | Applicable | Erreurs RFC 9457 sans détail, `no-store`, corrélation | `TraitementErreursControllerTest`, `SecuriteTest` |
| API9 Inventaire | Applicable | OpenAPI versionné, une ligne SLO par opération | `ContratApiDocumentationTest` |
| Injection (Top 10 A03) | Applicable | SQL paramétré, tri en liste blanche, `LIKE` échappé | `doitRefuserUnTriHorsListeBlanche`, `PatientLectureAdaptateurTriTest` |
| Données sensibles en clair (A02) | Applicable | AES-GCM, HMAC, masque, traces masquées, aucune valeur dans l'URL | `ChiffrementIdentifiantsAdaptateurTest`, `MasquageDesTracesTest` |
| API7 SSRF, API10 consommation d'API tierces | Non applicable | Aucun appel sortant dans ce récit | — |

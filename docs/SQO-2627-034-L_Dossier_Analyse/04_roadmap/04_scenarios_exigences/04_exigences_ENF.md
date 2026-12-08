# Scénarios — exigences non fonctionnelles ENF

> Exigences non fonctionnelles de travail ([ENF](../../02_exigences/02_exigences_non_fonctionnelles.md)) et leur vérification.
> La plupart se prouvent par l'architecture, les portes de qualité ou les tirs de performance plutôt que par un scénario métier.
> Légende : [README](README.md).

| Exigence | Scénario / vérification | Mode | Statut |
|---|---|---|---|
| ENF-001 Accès (navigateur, rôles) | Aucune page sans session ; route sans permission refusée (refus par défaut). | BDD `00-socle` (401) ; BDD `07-droits-securite` ; E2E `mt02ter-connexion` | ✅ |
| ENF-002 Hébergement | Installation dédiée conteneurisée (ADR 0024). | 📄 | 📄 |
| ENF-003 Sécurité et confidentialité | Identifiants chiffrés, masqués, démasquage consigné ; aucun renseignement dans les journaux. | BDD `04-parcours-patients` ; INT `JournalisationTest`, ArchUnit | ✅ |
| ENF-004 Identité (OIDC, annuaire) | Jeton OIDC validé ; émetteur inconnu refusé. | INT ; E2E `st14-authentification` | ✅ |
| ENF-005 Compatibilité | Navigateur standard, exports OOXML. | E2E ; BDD `02-indicateurs` (exports) | ✅ |
| ENF-006 Mobilité | 390 et 768 px sans débordement. | E2E `ecrans` | ✅ |
| ENF-007 Disponibilité | SLO de disponibilité, sondes de santé. | 📄 SLO ; INT | 📄 |
| ENF-008 Soutien | Engagements de soutien en français. | 🤝 | 📄 |
| ENF-009 SLA | Niveaux de service. | 📄 `docs/performance/sli-slo-sla.md` | 📄 |
| ENF-010 Audit | Journal de configuration chaîné ; journal des consultations ; dossier de preuves. | BDD `07-droits-securite` ; E2E `mt05-journal`, `mt09c-preuves` | ✅ |
| ENF-011 Sauvegarde et reprise | Procédure, RPO/RTO. | 📄 | 📄 |
| ENF-012 Maintenabilité | Architecture hexagonale vérifiée (ArchUnit, ESLint), couverture ≥ 96 %, mutation. | INT `ArchitectureTest`, `ResidenceTest` ; portes JaCoCo | ✅ |
| ENF-013 Environnements | Test, formation, production séparés (bases distinctes). | 📄 | 📄 |
| ENF-014 Exploitabilité | Journaux corrélés, métriques Prometheus, santé. | `JournalisationTest`, `ContexteJournalTest`, `AlertesPrometheusTest` ; 📄 `docs/exploitation/` | ✅ |
| ENF-015 Formation | Environnement de formation (contexte `demo`). | 📄 | 📄 |
| ENF-016 Évolutivité | Nouveaux programmes, règles, connecteurs sans redéploiement. | BDD `01-surveillance`, `06-interoperabilite` | ✅ |
| ENF-017 Performance | p95 par route (tableau SLO), tirs JMeter. | PERF `perf/plans/*` | ◐ 35 routes mesurées sur 236 ; campagne complète de nuit |
| ENF-018 Résilience | Erreur technique → AR et reprise par l'émetteur ; idempotence MSH-10. | BDD `06-interoperabilite` « Doublon » ; INT | ✅ |
| ENF-019 Confidentialité des environnements | Aucune donnée client versionnée ; données de test fictives. | 📄 ; revue | 📄 |
| ENF-020 Accessibilité WCAG 2.2 AA / SGQRI 008 | axe-core à 0 dans chaque état, 4 largeurs, cibles ≥ 44 px. | E2E `ecrans` et spécifications | ✅ |
| ENF-021 Classification (aucun contenu conservé) | Message reçu : trace sans contenu ; motif d'exception stable. | BDD `06-interoperabilite` « Exceptions » | ✅ |
| ENF-022 Minimisation | Export dé-identifié par défaut ; nominatif motivé. | BDD `07-droits-securite` « Export nominatif motivé » | ✅ |
| ENF-023 Cycle de vie (conservation) | Durées par catégorie, archivage, disposition approuvée. | BDD `07-droits-securite` « Conservation et archivage » | ✅ |
| ENF-024 Gouvernance | Publication par une autre personne ; journal. | BDD `01-surveillance` | ✅ |
| ENF-025 Vérification | Portes de qualité, ADR, revues. | 📄 ; INT | ✅ |
| ENF-026 Hébergement (résidence des données) | Données au Québec, installation chez l'organisme. | 📄 | 📄 |
| ENF-027 Portabilité | Export complet du tenant. | BDD `07-droits-securite` « Portabilité » | ✅ |
| ENF-028 Incidents | Incident de confidentialité consigné, notification. | BDD `07-droits-securite` « Des démasquages répétés… ouvrent un événement de sécurité » | ✅ |
| ENF-029 Destruction | Destruction d'un tenant après double approbation, attestation. | E2E `mt09b-destruction` ; INT | ✅ |
| ENF-030 Confidentialité du personnel | Démasquage permission + motif + consignation. | BDD `04-parcours-patients` « Démasquage motivé » | ✅ |
| ENF-031 Performance (temps de réponse 2 s) | Budgets p95 ≤ 2 s. | PERF | ◐ 35 routes mesurées sur 236, toutes sous 2 s (8 au-dessus du budget de leur classe, au plus 1,4 s) ; campagne complète de nuit |

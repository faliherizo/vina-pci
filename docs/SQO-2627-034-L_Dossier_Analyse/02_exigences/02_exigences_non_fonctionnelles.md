# Exigences non fonctionnelles

| ID | Domaine | Exigence | Statut |
|---|---|---|---|
| ENF-001 | Accès | Accès web sécurisé et compatible avec les exigences RTSS mentionnées au Devis. | [SOURCE] |
| ENF-002 | Hébergement | Solution en adéquation avec l'orientation infonuagique de l'établissement. | [SOURCE] |
| ENF-003 | Sécurité/confidentialité | Respecter les exigences de sécurité de l'information et de protection des renseignements personnels de Santé Québec et du MCN. | [SOURCE] |
| ENF-004 | Identité | L'environnement décrit Active Directory avec LDAP pour l'authentification des applications. | [SOURCE] |
| ENF-005 | Compatibilité | Compatibilité avec Windows 11; navigateurs Edge ou Chrome. | [SOURCE] |
| ENF-006 | Mobilité | Environnement utilisateur comprenant postes, portables, téléphones intelligents iOS/Android et tablettes iOS/Android. | [SOURCE] |
| ENF-007 | Disponibilité | Disponibilité/performance attendues selon conditions contractuelles; les objectifs chiffrés restent à obtenir. | [SOURCE/À VALIDER] |
| ENF-008 | Soutien | Service en français, couverture 8h–16h30 du lundi au vendredi et 8h–16h les fins de semaine et jours fériés. | [SOURCE] |
| ENF-009 | SLA | P1 prise en charge 4 h, résolution 1 jour ouvrable; P2 1 jour/2 jours; P3 2 jours/4 jours; P4 5 jours/10 jours. | [SOURCE] |
| ENF-010 | Audit | Journalisation et traçabilité des actions sensibles. | [DÉDUCTION] |
| ENF-011 | Sauvegarde/reprise | Recommander et mettre en place sauvegarde/restauration des données et récupération applicative. | [SOURCE] |
| ENF-012 | Maintenabilité | Maintenir modules, bases de connaissance et thésaurus nécessaires pendant au moins 10 ans. | [SOURCE] |
| ENF-013 | Environnements | Fournir production et test distincts; test ne modifie pas les données de production. | [SOURCE] |
| ENF-014 | Exploitabilité | Fournir outils de diagnostic, tutoriels et documents d'installation. | [SOURCE] |
| ENF-015 | Formation | Formation et documentation en français. | [SOURCE] |
| ENF-016 | Évolutivité | Pouvoir faire évoluer règles et fonctionnalités selon changements légaux, politiques et règlements. | [SOURCE] |
| ENF-017 | Performance | Les temps de réponse et volumes cibles doivent être définis et testés (proposition : ENF-031). | [À VALIDER] |
| ENF-018 | Résilience | RTO/RPO, disponibilité cible, redondance et plan de reprise doivent être contractualisés (proposition : RPO 15 min, RTO 4 h, SLO 99,9 %). | [À VALIDER] |
| ENF-019 | Confidentialité des environnements | Les données de test doivent être fictives ou copie protégée/anonymisée selon approbation. | [PROPOSITION/À VALIDER] |
| ENF-020 | Accessibilité | WCAG 2.2 niveau AA et SGQRI 008 3.0 (standard québécois) sur tout écran : 0 violation axe-core par écran × état × thème, clavier complet, contrastes calculés, cibles ≥ 44 px, aucune superposition, 390 à 1680 px. | [PROPOSITION] standard de l'équipe |
| ENF-021 | Classification | Données PCI = renseignements de santé (LRSSS, RLRQ c. R-22.1), distincts des renseignements personnels (c. A-2.1). | [SOURCE] CT-0.01.23–24 |
| ENF-022 | Minimisation | Forme non directement identifiante chaque fois que possible ; collecte limitée au nécessaire. | [SOURCE] CT-10.15.03 a |
| ENF-023 | Cycle de vie | Mesures de sécurité de la collecte à la destruction ; rétention configurable par catégorie. | [SOURCE] CT-10.15.02 b |
| ENF-024 | Gouvernance | Responsable de la sécurité de l'information désigné ≤ 10 jours après l'adjudication. | [SOURCE] CT-10.15.02 c |
| ENF-025 | Vérification | Preuves de sécurité exportables à la demande (journaux, configuration, rapports de tests). | [SOURCE] CT-10.15.02 d |
| ENF-026 | Hébergement | Produits et services technologiques autorisés par l'organisme pour les renseignements de santé. | [SOURCE] CT-10.15.03 d iii, Q-14 |
| ENF-027 | Portabilité | Export complet d'un tenant (données, configuration, journaux) en format structuré, sans frais, à la demande. | [SOURCE] CT-10.15.03 d vi |
| ENF-028 | Incidents | Signalement immédiat d'un événement de sécurité (6 rubriques), enquête, rapport post-événement, preuve préservée. | [SOURCE] CT-10.15.04 |
| ENF-029 | Destruction | Destruction irréversible sur demande et au terme du contrat, attestée ; effacement cryptographique des sauvegardes. | [SOURCE] CT-10.15.05 |
| ENF-030 | Confidentialité du personnel | Engagement de confidentialité signé par toute personne affectée avant tout accès. | [SOURCE] CT-10.15.03 d ii |
| ENF-031 | Performance | Cibles par classe d'opération (L1 ≤ 150 ms, L2 ≤ 300 ms, E1 ≤ 500 ms au p95) — [SLI/SLO/SLA](../../performance/sli-slo-sla.md). | [PROPOSITION] à valider |

## Niveaux de service contractuels (annexe 5 du Devis)
| Priorité | Prise en charge | Cible de résolution | Catégorisation |
|---|---:|---:|---|
| P1 Haute | 4 h | 1 jour ouvrable | Application inutilisable, sans contournement |
| P2 Moyenne | 1 jour ouvrable | 2 jours ouvrables | Utilisable ou contournement disponible |
| P3 Basse | 2 jours ouvrables | 4 jours ouvrables | Problème localisé d'un utilisateur, contournement disponible |
| P4 Information | 5 jours ouvrables | 10 jours ouvrables | Demande d'information/commentaire |

**Point à clarifier :** le Devis donne les cibles de prise en charge/résolution, mais ne précise pas explicitement si le décompte se fait en heures ouvrées ou calendaires pour chaque priorité.

## Multi-tenant et paramétrage

Les règles transverses (isolation par tenant, aucune référence fonctionnelle figée, administration par tenant, critères d'acceptation MT-CA-1 à MT-CA-8) sont définies **une seule fois** dans [`07_architecture_multitenant_parametrage.md`](../03_architecture/07_architecture_multitenant_parametrage.md). Ce document s'y conforme et ne les répète pas.

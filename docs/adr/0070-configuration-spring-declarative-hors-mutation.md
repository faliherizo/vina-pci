# ADR 0070 — Classes de configuration Spring purement déclaratives exclues de la mutation, nommément

- **Statut :** Accepté (22 décembre 2026) · **Précise :** la porte de mutation (MSI ≥ 80 % global, ≥ 90 % domaine) du
  [CLAUDE.md](../../CLAUDE.md) et des [normes de développement](../normes/04-normes-de-developpement.md)

## Contexte
La mutation serveur (PIT, profil `pitest`, flux `mutation-serveur.yml`, 26 modules × 4 couches) a été mesurée sur toutes les classes
le 22 décembre 2026 : **92,91 %** global (8813/9486). Les 44 classes `<module>.infrastructure.config.Configuration*` portent 459
mutants, dont **398 survivent**, presque tous « valeur de retour remplacée par `null` » sur une méthode `@Bean`. Elles suffisent à
faire échouer cinq lots d'infrastructure (incident, evenement, eclosion, retention, surveillance) et retirent 4 points au score
global : sans elles, il est de **96,95 %**.

Ces mutants survivent parce que PIT ne peut pas les observer, et non parce qu'aucun test ne vérifie ce code. Un minion PIT remplace la classe mutée
à chaud dans une JVM où le contexte Spring des essais d'intégration est déjà construit et mis en cache : une méthode `@Bean` déjà
exécutée ne l'est plus, le bean d'origine reste en place. Le câblage est pourtant vérifié : le contexte démarre dans chaque essai
d'intégration (un bean absent ou `null` l'empêche de démarrer), et les comportements portés par la configuration ont leurs propres
essais (refus par défaut de toute route non déclarée, validation des jetons, verrou optimiste, rendu des erreurs du conteneur,
langue négociée).

Onze de ces classes, en revanche, contiennent une logique que PIT mesure : des mutants y sont tués par des essais unitaires
(choix du dialecte, intégration et MLLP, jetons de développement et OIDC, sécurité, extraction, planifications).

## Options
1. **Garder toutes les classes de configuration dans la mutation.** Le score reste faussé de 4 points, et cinq lots restent rouges
   pour une raison étrangère à la qualité des essais. Écarté.
2. **Exclure par motif** (`*.infrastructure.config.*` ou `*Configuration*`). Exclut aussi la logique mesurable des onze classes et
   toute configuration future que personne n'aura relue, ce qu'interdisent les normes (« un motif par classe, jamais un motif par
   paquet »). Écarté.
3. **Recréer le contexte Spring pour chaque mutant** (`@DirtiesContext`, essais sans cache). Multiplie la durée d'un lot par le nombre
   de mutants, au-delà du budget du flux. Écarté.
4. **Exclure nommément les classes purement déclaratives**, celles où PIT ne tue aucun mutant, et garder les autres. Retenu.

## Décision
**Option 4.** Le profil `pitest` de `backend/pom.xml` énumère sous `excludedClasses`, une par ligne, les 33 classes
ci-dessous. Toute nouvelle classe de configuration reste mutée tant qu'elle n'est pas ajoutée ici, après relecture, avec mise à
jour de cet ADR. Les onze classes à logique (`ConfigurationDialecte`, `ConfigurationIntegration`, `ConfigurationMllp`,
`ConfigurationJetonDeveloppement`, `ConfigurationJetonOidc`, `ConfigurationSecurite`, `ConfigurationExtraction` et les quatre
`ConfigurationPlanification*`) restent mutées ; leurs survivants (règles d'accès, pare-feu, validateur de jeton) sont traités
comme les autres.

La couverture JaCoCo n'est pas touchée : ces classes restent soumises au seuil par classe (≥ 96 % lignes).

- `ca.vinaitsolution.pci.alerte.infrastructure.config.ConfigurationAlerte`
- `ca.vinaitsolution.pci.analytique.infrastructure.config.ConfigurationAnalytique`
- `ca.vinaitsolution.pci.audit.infrastructure.config.ConfigurationAudit`
- `ca.vinaitsolution.pci.commun.infrastructure.config.ConfigurationCommune`
- `ca.vinaitsolution.pci.commun.infrastructure.config.ConfigurationConteneur`
- `ca.vinaitsolution.pci.commun.infrastructure.config.ConfigurationVerrouOptimiste`
- `ca.vinaitsolution.pci.configuration.infrastructure.config.ConfigurationModuleConfiguration`
- `ca.vinaitsolution.pci.eclosion.infrastructure.config.ConfigurationEclosion`
- `ca.vinaitsolution.pci.evenement.infrastructure.config.ConfigurationEvenement`
- `ca.vinaitsolution.pci.exposition.infrastructure.config.ConfigurationExposition`
- `ca.vinaitsolution.pci.identite.infrastructure.config.ConfigurationConnexionDemonstration`
- `ca.vinaitsolution.pci.identite.infrastructure.config.ConfigurationIdentite`
- `ca.vinaitsolution.pci.identite.infrastructure.config.ConfigurationRattachement`
- `ca.vinaitsolution.pci.identite.infrastructure.config.ConfigurationSession`
- `ca.vinaitsolution.pci.incident.infrastructure.config.ConfigurationIncident`
- `ca.vinaitsolution.pci.laboratoire.infrastructure.config.ConfigurationLaboratoire`
- `ca.vinaitsolution.pci.locataire.infrastructure.config.ConfigurationAvisArret`
- `ca.vinaitsolution.pci.locataire.infrastructure.config.ConfigurationLocataire`
- `ca.vinaitsolution.pci.mortalite.infrastructure.config.ConfigurationMortalite`
- `ca.vinaitsolution.pci.notification.infrastructure.config.ConfigurationAvisNotification`
- `ca.vinaitsolution.pci.notification.infrastructure.config.ConfigurationNotification`
- `ca.vinaitsolution.pci.organisation.infrastructure.config.ConfigurationOrganisation`
- `ca.vinaitsolution.pci.parcours.infrastructure.config.ConfigurationParcours`
- `ca.vinaitsolution.pci.parcours.infrastructure.config.ConfigurationRendezVous`
- `ca.vinaitsolution.pci.patient.infrastructure.config.ConfigurationFusionsPatient`
- `ca.vinaitsolution.pci.patient.infrastructure.config.ConfigurationPatient`
- `ca.vinaitsolution.pci.portabilite.infrastructure.config.ConfigurationPortabilite`
- `ca.vinaitsolution.pci.precaution.infrastructure.config.ConfigurationPrecaution`
- `ca.vinaitsolution.pci.referentiel.infrastructure.config.ConfigurationReferentiel`
- `ca.vinaitsolution.pci.retention.infrastructure.config.ConfigurationRetention`
- `ca.vinaitsolution.pci.soutien.infrastructure.config.ConfigurationSoutien`
- `ca.vinaitsolution.pci.surveillance.infrastructure.config.ConfigurationSurveillance`
- `ca.vinaitsolution.pci.transmission.infrastructure.config.ConfigurationTransmission`

## Conséquences
- Le score PIT mesure la détection des essais sur le code où elle est observable ; le chiffre publié est celui sans ces classes,
  et le chiffre brut reste calculable depuis les rapports.
- Une méthode `@Bean` ajoutée à une classe exclue n'est plus mutée. La relecture de toute modification de ces classes doit
  vérifier qu'elle reste déclarative (aucune condition, aucun calcul). Sinon, la logique va dans une classe dédiée, testée et mutée.
- Un essai de contexte qui ne démarre pas reste la seule protection contre un bean manquant : on ne désactive jamais le démarrage
  du contexte dans les essais d'intégration.

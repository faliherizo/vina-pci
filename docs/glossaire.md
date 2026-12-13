# Glossaire

> Langage métier de la plateforme PCI ; le code l'emploie tel quel (normes §3.1). Sigles du Devis : annexe 6 du
> [devis](SQO-2627-034-L_Dossier_Analyse/00_sources/01_devis_technique.md).

## Métier PCI

| Terme | Définition | Dans le code |
|---|---|---|
| Patient (usager) | Personne suivie par la PCI, unique dans un tenant | `Patient` |
| Identifiant patient | Valeur qui désigne un patient dans un système (NAM, n° de dossier, NAS…), typée par un type d'identifiant | `IdentifiantPatient` |
| Type d'identifiant | Définition, par le tenant, d'une sorte d'identifiant : portée, validation, sensibilité, masque, unicité | `TypeIdentifiant` |
| NAM | Numéro d'assurance maladie (RAMQ) | type configuré, code `NAM` |
| NAS | Numéro d'assurance sociale ; renseignement sensible, type inactif par défaut | type configuré, code `NAS` |
| Numéro de dossier | Identifiant attribué par l'ADT d'une installation (portée installation) | type configuré, portée `INSTALLATION` |
| Démasquage | Affichage en clair d'un identifiant masqué, soumis à permission et motif, consigné | `DemasquerIdentifiantRequete`, `IdentifiantDemasque` |
| Consultation sensible | Entrée du journal de consultation (preuve) | `ConsultationSensible` |
| État d'identité | Provisoire, confirmée ou fusionnée selon le rapprochement des sources | `EtatIdentite` |
| Cas (de surveillance) | Infection candidate ou confirmée au sens d'une définition de surveillance | `CAS` (MCD) |
| Définition de surveillance | Critères déclaratifs versionnés d'un programme (DACD, SARM, ERV, EPC, BAC, ISO, PAV…) | `DEFINITION_SURVEILLANCE` (MCD) |
| Séjour index | Séjour sorti dans la période étudiée, point de départ du calcul de réadmission (ST-18) | `ReadmissionVue.sejourIndex` |
| Réadmission | Première admission ultérieure du même patient, dans toute installation du tenant, dans le délai de réadmission suivant la sortie d'un séjour index | `ReadmissionVue`, `MesureReadmissions` |
| Délai de réadmission | Nombre de jours après la sortie (1 à 365, 30 par défaut) dans lequel une admission compte comme réadmission | `DelaiReadmission` |
| Taux de réadmission | Réadmissions ÷ séjours index × 100, à deux décimales ; absent sans séjour index | `TauxReadmission` |
| Rapport des événements | Dénombrement des événements cliniques d'un formulaire publié, pour une installation et une période (ex. complications DACD) (ST-19) | `RapporterEvenementsRequete`, `RapportEvenementsVue` |
| Répartition | Nombre d'événements par valeur d'un champ de liste du formulaire, du plus fréquent au moins fréquent ; « non renseigné » compris | `CompteValeurVue` |
| Précaution / isolement | Mesure appliquée à un patient (type et motif configurables) | `PRECAUTION` (MCD) |
| Portage | Statut de porteur d'un agent (BMR) sur une période | `PORTAGE` (MCD) |
| Éclosion | Regroupement de cas liés, avec lieux et mesures | `ECLOSION` (MCD) |
| Installation | Établissement du tenant (hôpital, CHSLD, MDAA…), type configurable | `INSTALLATION` (MCD) |
| Mission (de l'installation) | Mission exercée dans une installation (CH, CHSLD, CLSC…) : le type d'installation, valeur du catalogue désigné par le tenant (ST-36) | `AxeVentilation.MISSION`, `TypeInstallationVue` |
| Clientèle (d'une unité) | Population servie par une unité de soins (pédiatrie, néonatologie…) : valeur du catalogue des clientèles désigné par le tenant (ST-36 b) | `ClienteleId`, `ClienteleVue`, `AxeVentilation.CLIENTELE` |
| Tranche d'âge | Intervalle d'âge à l'admission défini par l'âge de début que choisit le tenant ; la dernière tranche est ouverte (ST-36 b) | `TranchesAge`, `TrancheAge`, `AxeVentilation.TRANCHE_AGE` |
| Unité occupée (au jour d'un cas) | Unité du dernier mouvement effectif du séjour commencé au plus tard le jour de début du cas (ST-36 b) | `Occupation`, `OccupationUnites` |
| Axe de ventilation | Regroupement selon lequel un taux est réparti en lignes (spécialité, médecin, période financière, pathogène, mission…) | `AxeVentilation`, `StrategieVentilation` |
| Fusion (de dossiers) | Rattachement d'un dossier patient en double à un autre, sans déplacer de données ; réversible par la défusion (ST-38, ADR 0041) | `FusionPatients`, `FusionId`, `OrigineFusion` |
| Dossier survivant / dossier absorbé | Dans une fusion, le survivant garde l'identité ; l'absorbé lui est rattaché et n'est plus proposé à la recherche | `FusionPatients.Parties` |
| Défusion | Annulation motivée d'une fusion : chaque dossier retrouve son autonomie | `DefusionnerPatientsCommande`, `MotifDefusion` |
| Vue consolidée | Fiche d'un dossier survivant qui réunit les données de ses dossiers absorbés (ST-38 b, ADR 0047) | `ListerDossiersReunisRequete`, `EquivalencesPatients` |
| Jeu de définitions de référence | Définitions de surveillance publiées (INSPQ) importées par le tenant pour comparer ses propres définitions (ST-31, ADR 0045) | `JeuDefinitionsReference`, `JeuReferenceVue` |
| Provenance (du décès) | Origine d'un élément du décès : saisi dans la fiche ou reçu de l'interface ADT (ST-34, ADR 0044) | `Provenance` (`SAISIE`, `INTERFACE`) |
| Type d'admission | Code PV1-4 reçu du système d'admission, conservé sur le séjour avant toute traduction (ST-33) | `TypeAdmissionVue` |
| Réadmission programmée | Admission dont le type reçu correspond, selon les correspondances du tenant, à une admission planifiée ; exclue du taux de réadmission (ST-33, C-64) | `TypeAdmissionVue`, `MesureReadmissions` |
| Chirurgien | Professionnel désigné par son code dans le catalogue des chirurgiens du tenant ; son nom vient du catalogue, jamais d'une saisie libre (ST-37, ADR 0046) | `PrecisionsIntervention.Chirurgien` |
| Transmission | Élément de la boîte d'envoi vers une destination externe (SI-SPIN, système d'admission) : charge minimisée, statut, reprises (ST-07 a, ST-28) | `Transmission`, `StatutTransmission` |
| Mode manuel SI-SPIN | Choix du tenant, dans la désignation, de saisir à la main les déclarations SI-SPIN quand l'interface n'est pas en service (ST-76, réponses E-115 et E-117) | `Designation.declarationsManuelles` |
| Déclaration à saisir | Déclaration SI-SPIN que la distribution n'envoie pas en mode manuel ; elle attend d'être reportée à la main dans SI-SPIN (ST-76) | `StatutTransmission.A_SAISIR` |
| Saisie manuelle | Marquage d'une déclaration reportée à la main dans SI-SPIN, avec son auteur et son moment ; une déclaration saisie n'est jamais envoyée (ST-76) | `Transmission.saisieManuellement`, `StatutTransmission.SAISIE_MANUELLE` |

## Plateforme

| Terme | Définition | Dans le code |
|---|---|---|
| Réseau étendu (WAN) | Lien entre un poste et la plateforme hors du réseau local : latence de plus de 100 ms, débit de 10 Mb/s (B.11.1), émulé par les tests | `B111.reseau` (E2E) |
| Budget d'écran | Temps maximal entre la navigation vers un écran et son affichage prêt (titre visible, requêtes de l'API terminées) : 2 s (ENF-031) | `B111.budgets.ecranMs` (E2E) |
| Tenant | Organisation cliente, frontière de sécurité et de configuration (ex. Santé Québec Outaouais) | `Locataire`, `LocataireId` |
| Permission | Capacité élémentaire définie par le logiciel (`patient.lire`) | chaînes déclarées dans `ReglesAcces…` |
| Profil métier de démonstration | Rôle **fictif** du contexte Liquibase `demo`, au moindre privilège, qui reproduit un acteur du client (conseillère, gestionnaire, pilote, microbiologiste, super-utilisateur, TI) avec un compte local et un compte Keycloak ; une donnée, jamais une règle du code (ST-67, ADR 0007) | `identite/demo.sql` (`demo-030`), `pci-demo-realm.json` |
| Import partiel du royaume | Import, à chaque déploiement OVH, des seuls comptes et rôles absents d'un royaume Keycloak (`ifResourceExists=SKIP`) : rien d'existant n'est modifié, un compte supprimé est recréé (ADR 0061) | `etapeComptesDemonstration` |
| Billet de soutien | Problème signalé par une personne d'un tenant et envoyé, avec son consentement, au soutien de l'éditeur : titre, description, page, capture facultative, fil de messages (ST-68, ADR 0060) | `Billet`, `BilletId` |
| Priorité de soutien | Niveau P1 (haute) à P4 (information) de l'annexe 5 du devis, qui fixe les délais de prise en charge et de résolution | `Priorite` |
| Échéance courante | Échéance de l'étape où se trouve un billet : prise en charge tant qu'aucune réponse de l'éditeur, résolution ensuite ; dépassée, le billet est en retard | `PolitiqueRetardBillet` |
| Consultation de capture | Lecture d'une capture par le soutien de l'éditeur, consignée (opérateur, heure) et montrée au demandeur | `ConsultationCaptureJpa`, `CapturesPlateforme` |
| Rôle | Ensemble de permissions défini par le tenant | `ROLE` (MCD, MT-07) |
| Socle | Module toujours actif, que la console ne permet pas de désactiver (référentiel, patient, identité…) ; affiché « Socle » dans la vue d'ensemble (ST-65) | `PolitiqueActivationModules.estSocle` |
| Adoption d'un module | Nombre de tenants où un module est actif, sur le total des tenants inscrits ; montrée par la vue d'ensemble de la plateforme (ST-65) | `SynthesePlateformeMappeur` |
| Famille de modules | Regroupement d'affichage des modules dans la console (surveillance, laboratoire, administration…) ; une règle du client, sans effet sur les droits (ST-65) | `familleDuModule` |
| Vue d'ensemble de la plateforme | Accueil de l'opérateur de l'éditeur (`/plateforme`) : décomptes des tenants actifs et suspendus, adoption de chaque module, sans aucun renseignement d'un tenant (ST-65) | `PageVueEnsemble` |
| Fonctionnalité (d'une permission) | Module qui déclare la permission, lu dans le préfixe de son code (`surveillance` pour `surveillance.lire`) ; regroupe les cases de l'écran des rôles (ST-69) | `regrouperParFonctionnalite` |
| Redéfinition d'un rôle | Changement du nom et des permissions d'un rôle existant, code inchangé, effectif à la requête suivante de ses détenteurs ; interdite à qui détient le rôle (ADR 0062). « Modifier un rôle » à l'écran et dans l'API désigne le même geste | `ModifierRoleGestionnaire`, `PolitiqueRedefinitionRole`, `Role.redefinir` |
| Retrait d'un rôle | Suppression d'un rôle du tenant et de ses permissions, permise seulement si aucune attribution ne le désigne ; distinct du retrait d'une valeur de catalogue (ST-69, ADR 0062) | `RetirerRoleGestionnaire`, `POST /api/v1/acces/roles/{id}/retrait` |
| Catalogue | Liste de valeurs administrable et versionnée par tenant | `CATALOGUE`, `VALEUR_CATALOGUE` (MCD) |
| Retrait (d'une valeur) | Fin définitive et datée de la période d'effet d'une valeur de catalogue ; la valeur reste dans l'historique | `ValeurCatalogue.retirer` |
| Suspension (d'une valeur) | Mise de côté réversible et non datée d'une valeur : elle n'est plus proposée dans les listes de choix, les données existantes restent intactes (MT-04 bis) ; contraire : réactivation | `ValeurCatalogue.suspendre`, `reactiver` |
| Disponibilité | État d'une valeur pour les nouvelles saisies : proposée ou suspendue | `Disponibilite` (`PROPOSEE`, `SUSPENDUE`) |
| Politique (de validation) | Stratégie du code choisie par la configuration d'un type | `Politique…` |
| Empreinte | HMAC de la valeur normalisée, pour rechercher sans déchiffrer | `Empreinte` |
| Masque | Affichage partiel d'une valeur (`••••••286`) | `ValeurMasquee` |
| Gabarit d'amorçage | Valeurs de départ appliquées à la création d'un tenant, modifiables | contexte Liquibase `demo` en local |
| Portée du tenant | Déclaration `app.locataire_id` par transaction, comparée par la RLS | `PorteeLocataire` |
| Reprise du système maison | Chargement des données de l'ancien « Service de protection des infections » (portages, précautions additionnelles, cas de surveillance, puis éclosions) depuis un fichier CSV au **gabarit** publié ou décrit par le pilote ; chaque ligne est rapprochée, traduite et reprise une fois (ST-47 à ST-50, ADR 0050) | `ReprendrePortagesGestionnaire`, `ReprendrePrecautionsGestionnaire`, `ReprendreFichierCasGestionnaire`, `ReprendreFichierEclosionsGestionnaire`, `Reprise` |
| Gabarit de reprise | Fichier CSV publié par la solution (colonnes nommées, données fictives) que le système maison remplit pour une reprise sans description des colonnes | `GabaritReprise` |
| Portée de la reprise | Date « Reprendre depuis » et, pour les portages, agents retenus, choisies par le pilote à chaque reprise et conservées au rapport ; une ligne hors de la portée n'est ni reprise ni rejetée (ST-52, réponse D-99) | `PorteeReprise` |
| Hors portée (anciennement « hors profondeur ») | Ligne levée, clôturée ou débutée avant la date « Reprendre depuis », ou portage d'un agent non retenu : comptée au rapport, non traitée, même si son patient est inconnu (ST-52) | `LignePortageRepris.HorsProfondeur`, `LignePrecautionReprise.HorsProfondeur`, `LigneCasRepris.HorsProfondeur` |
| Identité de reprise | Nom, prénom et date de naissance de l'usager désignés dans un fichier décrit ; ils permettent de créer le dossier d'un usager absent de la plateforme (ST-53) | `IdentiteReprise`, `RepertoirePatients#inscrire` |
| Origine (système maison) | Notes complémentaires et prélèvement d'origine d'un portage ou d'une précaution repris, consultés repliés sous la donnée ; jamais saisis ni modifiés dans la plateforme (ST-54) | `OrigineReprise`, `OriginePortage`, `OriginePrecaution` |
| Notes complémentaires | Texte libre du système maison qui documente l'évolution d'une situation (4 000 caractères au plus, sauts de ligne admis) ; renseignement de santé, absent de tout journal et rapport (ST-54) | `OrigineReprise.notes` |
| Prélèvement d'origine | Date et résultat (tel que l'écrit le système maison, non traduit) du prélèvement qui a fondé un portage ou une précaution repris ; date et résultat vont ensemble (ST-54) | `OrigineReprise.Prelevement` |
| Cadre de reprise | Partie commune à toutes les natures de reprise : provenance exigée, rapprochement du patient par le type d'identifiant choisi, refus métier converti en ligne rejetée, rapport conservé (ST-48, ADR 0050) | `CadreRepriseGestionnaire` |
| Donnée reprise | Colonne d'une nature de reprise, avec son caractère obligatoire et sa longueur maximale ; chaque nature en est une énumération (portages, précautions, cas) | `ChampRepris`, `ChampPortageRepris`, `ChampPrecautionReprise`, `ChampCasRepris` |
| Reprise de précautions | Port publié par le module `precaution` : crée une précaution reprise après avoir vérifié le patient du tenant, l'installation, les correspondances et les dates, dans sa propre transaction ; rend « reprise » ou « doublon » (ST-48) | `RepriseDePrecautions` |
| Reprise de cas | Port publié par le module `surveillance` : crée un cas repris après avoir vérifié le patient du tenant, l'installation ouverte au début, les correspondances du programme et de l'état et la date, dans sa propre transaction ; rend « reprise » ou « doublon » ; aucune décision ni événement (ST-49) | `RepriseDeCas` |
| Reprise d'éclosions | Port publié par le module `eclosion` : crée une éclosion reprise après avoir borné le système source, vérifié les installations du tenant ouvertes pendant la période, traduit catégorie, agent et mesures et contrôlé les dates, dans sa propre transaction ; rend « reprise » ou « doublon » (même numéro, même début) ; aucun événement (ST-50) | `RepriseDEclosions` |
| Éclosion reprise | Éclosion d'origine « reprise » : elle garde le numéro, le périmètre, la période et les mesures du système maison et porte son système source (« Reprise de SPI » sur la fiche) ; ouverture et clôture signées du pilote, aucun cas rattaché ; elle ne crée aucun signal ni alerte (ST-50, ADR 0050) | `Eclosion.reprendre`, `SystemeSource` |
| Cas repris | Cas de surveillance d'origine « reprise » (pilote, système source) : il porte l'état historique du système maison, sans décision consignée ; il n'est ni corrigeable ni transmis à SI-SPIN par la reprise (ST-49, ADR 0053) | `OrigineCas.Reprise`, `Cas.reprendre` |
| Acte reçu par interface | Intervention du bloc opératoire ou séance de dialyse transmise par un système source dans un message HL7 `BAR^P12` (un segment `PR1` par acte), traduite en exposition par les correspondances du tenant (ST-46, ADR 0051) | `MessageActes`, `ActesRecusVue`, `RecevoirActesGestionnaire` |
| Rendez-vous (eRDV) | Venue planifiée d'un usager en clinique, reçue du système eRDV en HL7 `SIU` (`S12` création, `S13`/`S14` déplacement ou modification, `S15` annulation) ; référence source unique par tenant, version incrémentée à chaque changement (ST-51, ADR 0054) | `RendezVous`, `MessageRendezVous`, `RendezVousRecuVue` |
| Porteur attendu en clinique | Usager porteur (portage actif) ou sous précautions additionnelles le jour de réception d'un rendez-vous à venir ; signalé une fois par version du rendez-vous par l'avis `PORTEUR_ATTENDU` (ST-51) | `PorteurAttenduSignale`, `RendezVousAttenduVue` |
| Clé d'extraction | Clé personnelle, révocable et bornée dans le temps, qu'Excel (Power Query) ou Power BI présente en en-tête `Bearer` pour lire les flux d'extraction au nom de la personne (ST-45, ADR 0049) ; seule son empreinte est conservée | `CleExtraction`, `JetonCleExtraction` |
| Flux d'extraction | Table à plat en CSV, dé-identifiée, en lecture seule, seule route ouverte à une clé d'extraction (`/api/v1/analytique/flux/**`) ; remplace le lien ODBC de B.2.5 | `FluxExtractionController`, `PorteeExtraction` |
| Empreinte du secret | Condensé SHA-256 du secret d'une clé d'extraction, comparé à temps constant ; le secret lui-même n'est jamais conservé | `EmpreinteSecret` |
| Avis dans l'application | Signalement d'un événement (type et moment seulement, sans renseignement de santé), visible selon les permissions du lecteur, marqué lu par chacun (ST-32) | `Avis`, `AvisId` |
| Avis d'arrêt planifié | Bandeau publié par l'éditeur au moins 24 h avant un arrêt de service, affiché aux tenants visés jusqu'à la fin de l'arrêt (ST-41) | `AvisArret`, `AvisArret.PREAVIS_MINIMAL` |
| Fait de sécurité | Événement de sécurité au format ECS acheminé vers le SIEM (authentification, refus d'accès…), sans aucun renseignement personnel (ST-40, ADR 0042) | `FaitSiem` |
| Défi anti-robot | Dispositif CAPTCHA de la page de connexion (B.10.19) : preuve de travail résolue en arrière-plan par le navigateur, sans casse-tête ni test cognitif (WCAG 2.2, 3.3.8), vérifiée par le fournisseur d'identité avant le mot de passe ; usage unique, échéance (ST-55, ADR 0055) | `DefiAntiRobot`, `ServiceDefiAntiRobot`, `GardeAntiRobot`, `FormulaireConnexionAntiRobot` |
| Preuve de travail | Calcul coûteux à faire, facile à vérifier : trouver le nombre `n` de `[0, borne]` tel que `SHA-256(sel + n)` vaille l'empreinte publiée ; la borne règle la difficulté | `ParametresDefi`, `defi-anti-robot.js` |
| Royaume | Espace d'identité isolé du fournisseur d'identité Keycloak (comptes, fédération à l'annuaire, flux, thème) ; un par tenant (ADR 0026) | `docker/keycloak/pci-demo-realm.json` |
| Palier | Environnement de déploiement de la chaîne de livraison, franchi dans l'ordre : dev (OVH), preprod et prod (Azure) ; chaque palier a ses secrets, ses réglages et, au-delà de dev, une approbation humaine (ADR 0057) | `PALIERS`, `CIBLES` (`deploiement/pipeline/paliers.mjs`) |
| Domaine des organisations | Domaine d'un palier dont chaque sous-domaine `<code>.<domaine>` désigne l'organisation `<code>` à la page de connexion ; il ne choisit que le fournisseur proposé, jamais le tenant de la session (ADR 0058) | `organisationDeLAdresse`, meta `pci-domaine-organisations` |
| Manifeste de livraison | Version livrée et chaque image désignée par son empreinte `sha256` ; seul objet transmis d'une étape et d'un palier à l'autre (ADR 0057) | `creerManifeste`, `lireManifeste` |
| Version validée | Composition et images d'un palier qui ont passé l'essai de fumée, gardées dans `valide/` ; cible du retour arrière (ADR 0057) | `etapesDeploiement` (« version validée ») |
| Retour arrière | Rétablissement automatique de la version validée quand une étape du déploiement échoue après la première écriture ; ne défait pas les migrations de schéma (restauration du vidage) | `etapeRetourArriere` |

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

## Plateforme

| Terme | Définition | Dans le code |
|---|---|---|
| Tenant | Organisation cliente, frontière de sécurité et de configuration (ex. Santé Québec Outaouais) | `Locataire`, `LocataireId` |
| Permission | Capacité élémentaire définie par le logiciel (`patient.lire`) | chaînes déclarées dans `ReglesAcces…` |
| Rôle | Ensemble de permissions défini par le tenant | `ROLE` (MCD, MT-07) |
| Catalogue | Liste de valeurs administrable et versionnée par tenant | `CATALOGUE`, `VALEUR_CATALOGUE` (MCD) |
| Retrait (d'une valeur) | Fin définitive et datée de la période d'effet d'une valeur de catalogue ; la valeur reste dans l'historique | `ValeurCatalogue.retirer` |
| Suspension (d'une valeur) | Mise de côté réversible et non datée d'une valeur : elle n'est plus proposée dans les listes de choix, les données existantes restent intactes (MT-04 bis) ; contraire : réactivation | `ValeurCatalogue.suspendre`, `reactiver` |
| Disponibilité | État d'une valeur pour les nouvelles saisies : proposée ou suspendue | `Disponibilite` (`PROPOSEE`, `SUSPENDUE`) |
| Politique (de validation) | Stratégie du code choisie par la configuration d'un type | `Politique…` |
| Empreinte | HMAC de la valeur normalisée, pour rechercher sans déchiffrer | `Empreinte` |
| Masque | Affichage partiel d'une valeur (`••••••286`) | `ValeurMasquee` |
| Gabarit d'amorçage | Valeurs de départ appliquées à la création d'un tenant, modifiables | contexte Liquibase `demo` en local |
| Portée du tenant | Déclaration `app.locataire_id` par transaction, comparée par la RLS | `PorteeLocataire` |
| Clé d'extraction | Clé personnelle, révocable et bornée dans le temps, qu'Excel (Power Query) ou Power BI présente en en-tête `Bearer` pour lire les flux d'extraction au nom de la personne (ST-45, ADR 0049) ; seule son empreinte est conservée | `CleExtraction`, `JetonCleExtraction` |
| Flux d'extraction | Table à plat en CSV, dé-identifiée, en lecture seule, seule route ouverte à une clé d'extraction (`/api/v1/analytique/flux/**`) ; remplace le lien ODBC de B.2.5 | `FluxExtractionController`, `PorteeExtraction` |
| Empreinte du secret | Condensé SHA-256 du secret d'une clé d'extraction, comparé à temps constant ; le secret lui-même n'est jamais conservé | `EmpreinteSecret` |

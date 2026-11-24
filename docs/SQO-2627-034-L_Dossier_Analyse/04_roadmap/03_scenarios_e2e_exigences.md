# Scénarios de bout en bout par exigence fonctionnelle

> **Remplacé (20 novembre 2026)** par l'[inventaire complet des scénarios par exigence](04_scenarios_exigences/README.md) : toutes
> les grilles (A, B, EF/EFT, ENF), avec les scénarios BDD du backend (`backend/src/bdd`). Cette matrice reste la référence des
> spécifications E2E ; ses écarts ont été traités ainsi : EFT-006 automatisé (`eft006-multi-tenant`), EF-017 prouvé en BDD
> (`07-droits-securite`, portée d'installation).

> Une ligne par scénario, rattachée à une exigence du client ([exigences fonctionnelles](../02_exigences/01_exigences_fonctionnelles.md),
> issues du [Devis](../00_sources/01_devis_technique.md)). Chaque scénario automatisé nomme sa spécification Playwright
> (`e2e/tests/`) et son jeu de données JSON (`e2e/donnees/`, validé au chargement par `e2e/src/donnees.ts`) : aucun littéral métier
> dans les tests. Les scénarios s'exécutent aux quatre largeurs (390, 768, 1280, 1680 px), avec contrôle axe-core et mise en page
> (`verifierConformite`) à chaque écran traversé. Mise à jour : 13 novembre 2026.

**Statuts** — ✅ automatisé · 🆕 automatisé le 13 novembre 2026 pour cette matrice · ◐ partiel (écart nommé) · ⛔ bloqué par une
question au client · ➖ vérifié hors E2E (intégration, architecture).

**Exécution** — ciblée : `PCI_BASE=pci_e2e docker compose --profile e2e run --rm e2e tests/ef002-programmes.spec.ts …` ;
toutes les spécifications : en fin de semaine ou de nuit (cadence du dépôt).

## 1. Surveillance

| Exigence | Scénario (étant donné · lorsque · alors) | Spécification · données | Statut |
|---|---|---|---|
| **EF-001** Surveillance prospective, en temps réel | Une définition publiée par une autre personne que son auteur · un résultat ORU conforme est reçu · un cas **candidat** naît aussitôt, jamais confirmé sans validation. | `st03-surveillance` · `st03-surveillance.json` | ✅ |
| EF-001 | Un cas candidat ou déclaré · une conseillère le décide selon le workflow du tenant · il passe à l'état choisi ; une décision concurrente est refusée (409). | `st02-cas` · `st02-cas.json` | ✅ |
| **EF-002** Programmes DACD, SARM, ERV, EPC, bactériémies, influenza, gastroentérite, syndromique | Pour **chacun des huit programmes** du devis (valeurs du catalogue du tenant) · un cas est déclaré pour un patient · le cas figure dans la fiche du patient avec son programme. | `ef002-programmes` · `ef002-programmes.json` | 🆕 |
| **EF-003** Procédures de soins (PAV, cathéter d'hémodialyse, sonde urinaire, ISO) | Pour **chacune des quatre procédures** (types d'exposition du tenant) · elle est déclarée dans la fiche du patient · l'exposition active est listée, retirable. | `ef003-procedures` · `ef003-procedures.json` | 🆕 |
| EF-003 | Une ventilation déclarée puis retirée · les dénominateurs de la période sont calculés · patients-jours et jours-exposition non nuls. | `st03bis-expositions` · `st03bis-expositions.json` | ✅ |
| EF-003 | Interventions et hémodialyses reçues des systèmes GIC / Renal insight. | — | ⛔ Q-04 |
| **EF-016** Pratiques uniformisées | Catalogue créé, valeur en vigueur, correspondance de code source ; seconde correspondance refusée puis remplacée. | `mt04-catalogues` · `mt04-catalogues.json` | ✅ |
| **EF-019** Règles configurables et évolutives | Définition rédigée, publiée par un approbateur, effective sans redéploiement ; indicateur révisé (version 2) ; formulaire d'événement publié par un autre que son auteur. | `st03-surveillance`, `st08-indicateurs`, `mt06b-formulaires` | ✅ |

## 2. Parcours, isolements, porteurs, éclosions

| Exigence | Scénario | Spécification · données | Statut |
|---|---|---|---|
| **EF-004** Isolements et transferts en temps réel | Admission, transfert, annulation et sortie ADT dans deux installations · la fiche est ouverte · deux séjours, transfert annulé gardé dans l'historique. | `st04-parcours` · `st04-parcours.json` | ✅ |
| EF-004 | Catalogues de précautions désignés · une précaution est déclarée puis levée dans la fiche · elle apparaît puis passe à l'historique. | `st04-parcours` | ✅ |
| **EF-006** Porteurs de BMR suivis tout au long du parcours | Un portage déclaré · le transfert du patient est rejoué · une seule alerte, accusée dans la file. | `st05-portages` · `st05-portages.json` | ✅ |
| EF-006 | Un message mis en exception · notification préparée par adresse désignée (canal courriel). | `mt08-notifications` · `mt08-notifications.json` | ✅ |
| **EF-005 / EF-021** Éclosions, cas liés | Un signal de regroupement · investigation, éclosion ouverte, cas rattaché avec justification · clôture refusée avant le dernier cas. | `st06-eclosions` · `st06-eclosions.json` | ✅ |
| EF-005 | Même parcours dans un milieu de vie (CHSLD) : le signal se calcule par installation, quel que soit son type. | `st06-eclosions` (installation générique) | ◐ aucun jeu CHSLD dédié |

## 3. Répartition, rapports, extractions

| Exigence | Scénario | Spécification · données | Statut |
|---|---|---|---|
| **EF-007** Répartition par installation, secteur, unité | Installations et unités créées dans la console ; l'unité d'un autre tenant est introuvable. | `mt03-installations` · `mt03-installations.json` | ✅ |
| EF-007 | Courbe épidémique hebdomadaire · ventilation des cas par installation. | `st08-indicateurs` · `st08-indicateurs.json` | ✅ |
| EF-007 | Ventilation par **unité** de soins. | — | ◐ le cas ne porte pas encore l'unité (ST-06) |
| **EF-008** Rapports à jour (courbes, lignes du temps, taux) | Indicateur révisé · taux recalculé avec version, période et périmètre ; ligne du temps et courbe d'une éclosion. | `st08-indicateurs`, `st06-eclosions` | ✅ |
| **EF-009** Extraction Word, Excel, PowerPoint | Pour **chaque format** (XLSX, DOCX, PPTX, CSV) · la liste des cas d'une période est exportée · fichier nommé d'après la période, au format attendu (signature OOXML « PK »). | `ef009-formats` · `ef009-formats.json` | 🆕 |
| EF-009 | Export dé-identifié par défaut (pseudonymes « P-… ») ; export nominatif sans motif refusé sur son champ ; résultat d'indicateur en XLSX. | `st08-indicateurs` | ✅ |
| **EF-022** Vues par rôle | L'indicateur monté en tête s'affiche en premier ; le menu de l'approbateur ne propose que ce que son rôle permet ; la console de l'opérateur est limitée à la plateforme. | `mt06-tableau-de-bord`, `ef014-droits`, `mt01bis-console` | ✅ 🆕 |

## 4. Interopérabilité

| Exigence | Scénario | Spécification · données | Statut |
|---|---|---|---|
| **EF-012** Systèmes sources | Pour **chaque système d'admission** (Clinibase CI, Clinibase MDAA, SICHELD) · une admission ADT^A01 est reçue par son connecteur · séjour visible dans la fiche du patient. | `ef012-sources` · `ef012-sources.json` | 🆕 |
| EF-012 | Connecteur créé dans l'interface · admission puis sortie ; unité inconnue → file des exceptions, rien d'enregistré. | `st01-adt` · `st01-messages.json` | ✅ |
| EF-012 | Résultat SIL-P (ORU^R01) traduit puis corrigé ; organisme sans correspondance → exception. | `st01bis-oru` · `st01bis-resultats.json` | ✅ |
| EF-012 | eClinibase / ERDV (rendez-vous), Radimage (imagerie). | — | ⛔ Q-04 (flux à confirmer) |
| **EF-010** SI-SPIN | Déclencheur désigné · un cas est décidé dans l'état désigné · transmission « en attente » vers SI-SPIN, sans tentative perdue. | `st07a-transmissions` · `st07a-transmissions.json` | ✅ |
| EF-010 / **EF-011** | Format SI-SPIN, échanges ESV2 et accusés de réception. | — | ⛔ Q-07 |
| **EF-013** Chargement initial de l'outil maison | Extraction historique chargée et rapprochée. | — | ⛔ Q-05 (ST-10) |

## 5. Patients, identifiants, recherche

| Exigence | Scénario | Spécification · données | Statut |
|---|---|---|---|
| **EF-020 / EF-025** Recherche et chronologie | Un patient · recherche par **nom et date de naissance** dans l'écran · il est trouvé ; une autre date de naissance l'exclut. | `ef020-recherche` · `ef020-recherche.json` | 🆕 |
| EF-025 | Un patient · recherche par **valeur exacte d'identifiant** (corps de la requête, jamais l'URL) · trouvé ; une valeur voisine ne trouve personne. | `ef025-recherche-identifiant` (écran) | ✅ |
| EF-020 | Chronologie régionale : séjours de deux installations dans la même fiche. | `st04-parcours` | ✅ |
| **EF-023** Fiche patient | Fiche avec nom, prénom, date de naissance et identifiants. | `st13-identifiants` · `st13-patients.json` | ✅ |
| EF-023 | Champs configurables activés par le tenant (sexe, langue, décès). | — | ◐ non livrés (Q-13) |
| **EF-024** Identifiants typés configurables | NAM et dossier par installation ; types attendus (code, sensibilité, état) dans la console. | `st13-identifiants` | ✅ |
| **EF-026** Masquage, démasquage motivé | Identifiant masqué sur la fiche ; démasquage avec motif, valeur affichée dans la modale ; démasquages au-delà du seuil → événement de sécurité. | `st13-identifiants`, `st12a-securite` | ✅ |
| **EF-027** Type de sensibilité élevée | Le NAS est inactif · son activation sans justification est demandée · refus sur le champ « justification », état inchangé. | `ef027-sensibilite` · `ef027-sensibilite.json` | 🆕 |

## 6. Droits, ergonomie, traçabilité

| Exigence | Scénario | Spécification · données | Statut |
|---|---|---|---|
| **EF-014** Création, modification, validation selon les droits | Pour **chaque accès** du jeu (consulter, déclarer, décider, paramétrer, consulter un patient) · l'approbateur l'essaie · le serveur accorde (200) ou refuse (403) selon son rôle ; l'administratrice est autorisée (400 sur une demande incomplète). | `ef014-droits` · `ef014-droits.json` | 🆕 |
| EF-014 | Rôle attribué dans l'interface → droits donnés, retirés à la révocation ; cas déclaré, corrigé puis validé. | `mt07-acces`, `st02-cas` | ✅ |
| **EF-015** Interface conviviale | Pour **chaque écran** de `ecrans.json` · ouvert à chaque largeur · titre visible, axe-core à 0, aucun débordement, cibles ≥ 44 px. | `ecrans` · `ecrans.json` | ✅ |
| EF-015 | Aucune page sans session ; reconnexion par profil ; déconnexion. | `mt02ter-connexion` · `mt02ter-connexion.json` | ✅ |
| **EF-017** Consultation régionale autorisée | Fiche réunissant les séjours de plusieurs installations ; données d'un autre tenant introuvables. | `st04-parcours`, `st13-identifiants` | ✅ |
| EF-017 | Utilisateur limité à une installation. | BDD `07-droits-securite` ; E2E `ef017-portee-installation` | ✅ |
| **EF-018** Historique et traçabilité | Journal de configuration (domaine, objet, version), chaîne intègre, export CSV ; transfert annulé gardé ; version du cas ; dossier de preuves (consultations, isolement). | `mt05-journal`, `st04-parcours`, `st02-cas`, `mt09c-preuves` | ✅ |

## 7. Exigences transverses multi-tenant

| Exigence | Scénario | Spécification · données | Statut |
|---|---|---|---|
| **EFT-001** Isolation | Installation, catalogue, patient d'un autre tenant introuvables ; attestation d'isolement calculée sur la base. | `mt03-installations`, `mt04-catalogues`, `st13-identifiants`, `mt09c-preuves` | ✅ |
| **EFT-002** Tenant résolu côté serveur | Tenant non inscrit ou suspendu refusé ; jeton de tenant refusé à la console. | `mt01-locataires` · `mt01-locataires.json` | ✅ |
| **EFT-003** Console d'administration du tenant | Catalogues, règles, tableaux de bord, formulaires, rôles, notifications, rétention, transmissions paramétrés dans l'interface. | `mt04`, `st03`, `mt06`, `mt06b`, `mt07`, `mt08`, `mt08b-retention`, `st07a` | ✅ |
| **EFT-004** Configuration versionnée, auditée, approuvée | Publication par une autre personne ; version au journal ; chaîne vérifiée. | `st03-surveillance`, `mt05-journal`, `mt06b-formulaires` | ✅ |
| **EFT-005** Appliquée sans redéploiement | Définition publiée → effective sur le résultat suivant ; déclencheur désigné → effectif à la décision suivante. | `st03-surveillance`, `st07a-transmissions` | ✅ |
| **EFT-006** Utilisateur dans plusieurs tenants | Le même sujet connecté à l'organisation de démonstration puis à l'organisation voisine ne voit que les données de chacune. | `eft006-multi-tenant` · `eft006-multi-tenant.json` ; BDD `08-configuration-multitenant` | ✅ |
| **EFT-007** Traitements asynchrones dans le contexte du tenant | Notification préparée par le traitement planifié ; transmission distribuée ; export complet téléchargé. | `mt08-notifications`, `st07a-transmissions`, `mt09-export` | ✅ |
| **EFT-008** Console opérateur séparée | Tenant inscrit, suspendu, détruit après approbation d'une autre personne ; aucun accès clinique. | `mt01bis-console`, `mt09b-destruction` | ✅ |

## 8. Écarts restants

| Écart | Exigence | Suite proposée |
|---|---|---|
| ~~Recherche par identifiant absente de l'écran~~ | EF-025 | Livrée le 22 novembre 2026 : zone « Recherche par identifiant » de l'écran UI-31 ; E2E `ef025-recherche-identifiant` |
| Ventilation par unité de soins | EF-007 | Porter l'unité sur le cas (ST-06) |
| Champs patient configurables | EF-023 | Après réponse à Q-13 |
| Scénario multi-tenant d'un même utilisateur | EFT-006 | Spécification `eft006-multi-tenant` avec les profils de connexion de démonstration |
| ~~Scénario d'utilisateur limité à une installation~~ | EF-017 | Automatisé le 22 novembre 2026 : E2E `ef017-portee-installation` |
| Interfaces GIC, Renal insight, eClinibase, ERDV, Radimage ; SI-SPIN / ESV2 ; migration | EF-003, EF-010 à EF-013 | Bloqués par Q-04, Q-05, Q-07 |

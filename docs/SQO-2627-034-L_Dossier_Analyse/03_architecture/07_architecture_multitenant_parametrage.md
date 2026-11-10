# Architecture multi-tenant et paramétrage administrable — source unique

> **Document de référence.** Les règles transverses multi-tenant ne sont écrites qu'ici ; tous les autres documents y renvoient.
> Décisions formelles : [ADR 0004](../../adr/0004-multi-locataire-base-partagee-rls.md) (isolation),
> [ADR 0005](../../adr/0005-configuration-dynamique-par-catalogues.md) (configuration dynamique),
> [ADR 0007](../../adr/0007-permissions-codees-roles-configurables.md) (permissions et rôles).
> Mise en œuvre dans le code : [architecture logicielle §4–§6](../../architecture/02-architecture-logicielle.md).

## 1. Décision et vocabulaire

La plateforme PCI est **multi-tenant dès sa conception** : une seule version applicative sert plusieurs organisations clientes.
Chaque tenant possède ses données, référentiels, règles, utilisateurs, rôles, connecteurs, modèles de rapports et paramètres.
Le tenant est une **frontière de sécurité et de configuration**, pas seulement une colonne.

| Terme | Définition | Dans le code |
|---|---|---|
| **Tenant** | Organisation cliente et périmètre contractuel (ex. Santé Québec Outaouais). | `Locataire`, `LocataireId` |
| **Installation** | Établissement rattaché au tenant (hôpital, CHSLD, MDAA, centre de réadaptation). Son **type** est un référentiel du tenant. | `Installation` (module `organisation`) |
| **Secteur / unité** | Sous-périmètre d'une installation, utilisé pour l'accès et les indicateurs. | `Unite` |
| **Utilisateur** | Identité humaine fédérée ; affectée à un ou plusieurs tenants **sur autorisation explicite**. | `Utilisateur`, `Affectation` |
| **Permission** | Capacité élémentaire **définie par le code** (`patient.lire`, `patient.identifiant.demasquer`). | énumération `Permission` |
| **Rôle** | Ensemble de permissions **défini par le tenant** (données, jamais du code). | `Role` (module `identite`) |
| **Catalogue** | Liste de valeurs administrable et versionnée (pathogènes, types d'identifiant, types d'isolement…). | module `referentiel` |

Un tenant ≠ un établissement : le dossier `…_Complet_SVG` employait « tenant » pour un établissement ; ce sens est **abandonné**.

## 2. Règle « aucune référence fonctionnelle figée »

Aucun élément fonctionnel variable n'est codé en dur dans l'application, les migrations de schéma ou les maquettes. Sont des
**données de configuration par tenant**, versionnées : pathogènes et surveillances ; types d'identifiant patient ; codes et
correspondances des systèmes sources ; règles, critères, seuils, fenêtres et dénominateurs ; statuts métier et transitions ;
types d'installation, d'isolement, de précaution, d'éclosion ; formulaires, champs, obligations et validations ; menus,
widgets, tableaux de bord, filtres ; modèles de rapports et d'exports ; rôles et portées ; installations et unités ;
destinataires, canaux et horaires de notification ; paramètres non secrets d'intégration ; calendriers et rétention.

**Le code contient seulement** : le moteur générique, les invariants techniques et de sécurité, les **schémas** de configuration,
les **permissions** et les **stratégies** sélectionnables par la configuration (algorithme de validation d'identifiant,
type de critère de règle, format d'export). Une stratégie est ajoutée par le code (principe ouvert/fermé) ; **le tenant
choisit et paramètre, il n'écrit jamais de code** et ne fournit jamais d'expression exécutable arbitraire.

**Données d'amorçage.** Les valeurs de départ (ex. types d'identifiant NAM, numéro de dossier, NAS ; installations de la liste du
Devis) sont chargées par un **gabarit d'amorçage** appliqué à la création d'un tenant ou par le chargement initial ; elles sont
modifiables et désactivables, marquées comme telles, et ne sont jamais présentées comme règles de production non confirmées.
Les migrations de schéma (Liquibase) ne contiennent aucune donnée propre à un client.

## 3. Architecture logique

```mermaid
flowchart TB
  U[Utilisateur] --> IDP[Fournisseur d'identité du tenant<br/>Entra ID / AD FS / OIDC]
  IDP -->|jeton signé : sub, locataire| GW[API — filtre de sécurité]
  GW --> CTX[ContexteLocataire<br/>tenant établi par le jeton]
  CTX --> AUTH[Autorisation : permission × portée × état]
  AUTH --> APP[Cas d'utilisation génériques]
  APP --> CFG[Configuration publiée du tenant<br/>catalogues versionnés]
  APP --> DATA[(PostgreSQL<br/>locataire_id NOT NULL + RLS forcée)]
  APP --> AUD[Journal d'audit et de consultation<br/>par tenant, append-only]
  APP --> CRY[Chiffrement par champ<br/>clé hors base]
  INT[Connecteurs HL7 / ESV2] -->|tenant résolu par la route du connecteur| APP
  ADMIN[Console d'administration du tenant] --> GW
  PLAT[Console plateforme<br/>/api/plateforme/v1] --> REG[Registre des tenants<br/>aucune donnée clinique]
```

## 4. Isolation — règles non négociables

1. **Résolution côté serveur.** Le tenant provient du **jeton** validé (revendication `locataire`) et de l'affectation de
   l'utilisateur ; un en-tête, un paramètre ou un champ de formulaire n'est **jamais** une preuve. Absence ou incohérence → refus.
   Aucun tenant par défaut, aucun repli.
2. **Données.** Toute table métier porte `locataire_id NOT NULL` ; toute unicité et tout index commencent par `locataire_id` ;
   toute association entre deux entités du tenant impose le même `locataire_id` (clé étrangère composite).
3. **Défense en profondeur.** Chaque transaction déclare son tenant (`set_config('app.locataire_id', …, true)`) ; chaque table
   métier a la **RLS activée et forcée** et l'application se connecte avec un rôle **non propriétaire** des tables. Le filtre
   applicatif seul ne suffit pas, la RLS seule non plus : les deux sont exigés et testés.
4. **Ressource d'un autre tenant → 404**, jamais 403 (on ne confirme pas l'existence).
5. **Traitements asynchrones, files, caches, fichiers, exports, index de recherche, journaux** : le tenant est une dimension
   obligatoire ; un message sans tenant valide est mis en quarantaine et journalisé.
6. **Deux espaces d'API.** Métier `/api/v1/**` (jetons de tenant) et plateforme `/api/plateforme/v1/**` (rôle `SUPER_ADMIN`,
   émetteur de l'éditeur, MFA). Refus croisé testé. L'espace plateforme ne lit **aucune donnée clinique**.
7. **Support.** Aucun accès clinique implicite ; accès exceptionnel **juste-à-temps** : justifié, approuvé, limité dans le temps,
   journalisé, et conditionné à un engagement de confidentialité enregistré (ENF-030).
8. **Clés.** Clé de chiffrement des champs sensibles **par tenant** : dérivée d'une clé maîtresse hors base (squelette), puis clé
   maîtresse dédiée par tenant dans un coffre (MT-09), dont la destruction rend ses sauvegardes illisibles (ENF-029).

## 5. Catalogue des paramètres administrables

| Domaine | Paramètres | Contrôle | Module |
|---|---|---|---|
| Tenant | Nom, code, statut, langues actives, fuseau, formats, identité visuelle | Unicité du code, activation/suspension par la plateforme | `locataire` |
| Organisation | Installations (type, codes source, dates d'activité), unités, hiérarchie | Historisation, cohérence installation/unité | `organisation` |
| Identifiants patient | Types d'identifiant : portée, validation, sensibilité, masquage, unicité, motif de démasquage, activation | Type `ELEVEE` activable seulement avec justification | `referentiel` |
| Surveillance | Pathogènes, syndromes, définitions de cas, critères, seuils, fenêtres, dénominateurs | Version, simulation, approbation PCI, date d'effet | `referentiel`, `surveillance` |
| Nomenclatures | Codes, libellés multilingues, alias, correspondances source → cible | Détection de collision, historique | `referentiel` |
| Formulaires et workflows | Champs (configurables), obligations, validations, statuts, transitions | Transitions autorisées, champs requis par état | `configuration` |
| Interface | Menus, ordre, visibilité, widgets, colonnes, filtres | Contrôle par permission, accessibilité | `configuration` |
| Accès | Rôles (ensembles de permissions), portées, délégations | Moindre privilège, séparation des tâches | `identite` |
| Intégrations | Connecteurs, routes, correspondances, cadence, reprise | Secret par **référence** au coffre seulement | `integration` |
| Notifications | Événements, destinataires, modèles, canaux, plages horaires | Prévisualisation, minimisation du contenu | `notification` |
| Analytique | Indicateurs, formules, modèles, filtres, exports, planifications | Définition explicite, traçabilité du calcul | `analytique` |
| Gouvernance | Rétention par catégorie, journalisation, accès support, export et clôture du tenant | Validation sécurité / protection des renseignements | `locataire`, `audit` |

**Héritage explicite :** valeur de plateforme par défaut → surcharge tenant → (si autorisé) surcharge installation. L'écran
d'administration affiche la provenance de la valeur effective. Un paramètre clinique n'est jamais modifié par simple surcharge.

## 6. Cycle de vie d'une configuration

`Brouillon → validation syntaxique → simulation → approbation (métier ou sécurité selon criticité) → publication → prise d'effet → archivage`

- Toute publication crée une **version immuable** (contenu, schéma, auteur, approbateur, motif, date d'effet, différence).
- Un retour arrière **publie une nouvelle version** ; l'historique n'est jamais réécrit.
- Les résultats calculés (cas détecté, indicateur) référencent la **version** de règle et de catalogue utilisée.
- Séparation des tâches : l'auteur d'une règle clinique ne peut pas l'approuver.
- Prise d'effet **sans recompilation ni redéploiement** ; invalidation ciblée des caches du seul tenant concerné.
- Catalogues de faible criticité (libellé, ordre d'affichage) : publication directe journalisée, sans approbation.

## 7. Cycle de vie d'un tenant (console plateforme)

| Étape | Effet | Exigence |
|---|---|---|
| Provisionner | Création du registre, du fournisseur d'identité, des clés, application du gabarit d'amorçage | MT-01 |
| Activer / suspendre | Suspension : authentification refusée, données intactes | MT-01 |
| **Exporter** | Export complet données + configuration + journaux en formats ouverts (CSV/JSON), chiffré, journalisé | **ENF-027** (CT-10.15.03 d vi) |
| **Détruire** | Purge des lignes du tenant, des fichiers, des index, destruction de sa clé (effacement cryptographique des sauvegardes), attestation de destruction | **ENF-029** (CT-10.15.05) |
| Tenant de formation | Tenant distinct, données fictives, même version — répond au besoin d'environnement de formation (Q-06) | C-05 |

## 8. Critères d'acceptation transverses (MT-CA)

| ID | Critère | Vérification automatisée |
|---|---|---|
| MT-CA-1 | Un utilisateur du tenant A ne peut ni lire, ni modifier, ni rechercher, ni exporter, ni deviner une ressource de B (réponse 404). | Suite d'isolation API + JDBC |
| MT-CA-2 | Une même version sert A et B avec des catalogues différents, sans branche conditionnelle par client. | Test d'intégration à deux tenants |
| MT-CA-3 | Une configuration publiée prend effet sans redéploiement ; la version antérieure reste consultable. | Test d'intégration |
| MT-CA-4 | Une requête, un message ou une tâche sans tenant valide est refusé et journalisé. | Tests de sécurité |
| MT-CA-5 | Les résultats historiques restent explicables par la version de règle appliquée. | Test d'intégration |
| MT-CA-6 | Toute table métier a `locataire_id NOT NULL`, la RLS **forcée** et des index commençant par `locataire_id`. | Test d'inspection du catalogue PostgreSQL |
| MT-CA-7 | L'export d'un tenant est complet et la destruction d'un tenant n'affecte aucun autre tenant. | Test d'intégration à deux tenants |
| MT-CA-8 | Le rôle de connexion applicatif ne contourne pas la RLS (non propriétaire, sans `BYPASSRLS`). | Test d'inspection |

## 9. Console d'administration du tenant

Navigation : profil · organisation · **identifiants patient** · référentiels · règles de surveillance · formulaires et workflows ·
menus et tableaux de bord · utilisateurs et rôles · intégrations · notifications · rapports · audit et gouvernance.
Un administrateur de tenant ne voit jamais un autre tenant ni les paramètres réservés à la plateforme.
Maquettes : UI-16 (vue générale), UI-25 à UI-29, **UI-33** (types d'identifiant patient).

## 10. Risques et arbitrages

| Sujet | Risque | Traitement |
|---|---|---|
| Base partagée | Fuite logique | RLS forcée + filtre applicatif + tests d'isolation + rôle non propriétaire (ADR 0004) |
| Héritage de configuration | Valeur effective ambiguë | Provenance affichée ; priorité documentée |
| Règles cliniques modifiables | Détection erronée | Simulation, approbation PCI, versionnement |
| Voisin bruyant | Dégradation d'un tenant par un autre | Quotas par tenant ; tests de charge multi-tenant |
| Hébergement tiers | Interdiction de sous-contrat (Q-14) | Hébergeur autorisé par l'organisme ; décision avant la soumission |
| Migration du système maison | Données mal attribuées | Correspondance tenant/installation et réconciliation |

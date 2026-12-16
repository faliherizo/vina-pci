# ADR 0064 — Accès ODBC en lecture à un schéma de rapports dé-identifié

- **Statut :** Accepté (14 décembre 2026, ST-74 ; proposé le 13 décembre) · **Révise :** [ADR 0049](0049-extraction-excel-par-api-plutot-qu-odbc.md) ·
  **Dépend de :** [ADR 0063](0063-sql-server-moteur-de-livraison.md)

## Contexte
B.2.5 (souhaitable) : « configurer aisément un lien ODBC à partir d'un fichier Excel ou autres sur la base de données, afin d'extraire
des données directement à partir des tables ». L'ADR 0049 y répondait par une solution de rechange (flux dé-identifiés lus par Power
Query avec une clé personnelle), au motif qu'un lien direct contournerait le chiffrement du nom et du NAM (B.10.10), la journalisation
(B.9.1) et le contrôle d'accès (B.10.11). L'addenda 05 répond : « Les exigences du devis B.2.5 demeurent applicables » (E-118) ; les
extractions servent l'analyse, la surveillance et les rapports et **ne nécessitent pas de données nominatives** (E-119).

## Options
1. **Schéma de rapports dé-identifié** ouvert en ODBC, en lecture seule, un compte de base par tenant.
2. Accès ODBC aux tables de production avec un compte de lecture.
3. Maintenir la solution de rechange seule (ADR 0049).

## Décision
**Option 1.**
- Un schéma `rapports` de **vues** dé-identifiées par module (cas, portages, précautions, éclosions, expositions, séjours pour les
  dénominateurs) : aucune colonne de nom, de NAM, d'identifiant d'usager, de date de naissance complète ni de texte libre ; l'usager est
  représenté par un **pseudonyme stable par tenant** (empreinte à sel secret du tenant, non réversible), afin de compter et de relier les
  événements d'un même usager sans l'identifier.
- Un **compte ODBC par tenant**, créé par le pilote depuis la plateforme (`extraction.odbc.gerer`) : droit `SELECT` sur le seul schéma
  `rapports` ; le prédicat de sécurité du tenant (ADR 0063) lit le tenant lié au compte, jamais un paramètre fourni par le client.
  Mot de passe généré, montré une fois, révocable ; création, révocation et rotation journalisées (MT-05).
- Connexions et requêtes du compte tracées par la journalisation du SGBD (`log_connections` sur PostgreSQL, SQL Server Audit sur SQL
  Server) vers le SIEM (ADR 0042).
- La documentation de l'offre donne la chaîne ODBC et un classeur Excel d'exemple. Les flux de l'ADR 0049 restent offerts en complément
  (E-120 : Power Query autorisé, géré par une autre direction).

## Réalisation (ST-74, PostgreSQL)
Le moteur en service au dépôt est PostgreSQL ; la transposition à SQL Server suit les lots de ST-70 (ADR 0063, ADR 0067).

- **Changelog** `extraction/rapports.sql` : schéma `rapports` de six vues (`cas`, `portages`, `precautions`, `eclosions`, `expositions`,
  `sejours`), `security_barrier`, propriété de `pci_rapports` (sans connexion, sans BYPASSRLS).
- **Tenant du compte** : `rapports_interne.compte_odbc` associe chaque rôle `odbc_<16 hex>` à son tenant. La fonction
  `locataire_du_compte()` (SECURITY DEFINER au nom de `pci_rapports`, car une fonction appelée dans une vue s'exécute sous l'identité de
  l'appelant) lit la ligne de `session_user`. Sur chaque table lue par les vues, une politique **permissive** et une politique
  **restrictive** réservées à `pci_rapports` limitent la lecture à ce tenant : sans la restrictive, un compte qui positionnerait
  lui-même `app.locataire_id` passerait par la politique `isolation_locataire`.
- **Pseudonyme** : `sha256(sel du tenant ‖ identifiant interne)`, sel de 32 octets tiré à la création du premier compte, illisible des
  comptes ODBC. Il ne dépend pas de la clé de chiffrement des renseignements de santé (ADR 0040), qui reste dans l'application.
- **Gestion** : procédures `creer_compte`, `renouveler_compte`, `revoquer_compte` (SECURITY DEFINER), appelées par l'adaptateur JPA en
  procédures stockées. Le tenant est celui de la session de l'API, jamais un paramètre ; le nom suit un motif fixe ; le mot de passe
  n'arrive qu'en **vérificateur SCRAM-SHA-256**, calculé par l'application, donc jamais en clair dans la base ni dans ses journaux. Le
  compte créé n'appartient qu'à `pci_odbc` (lecture des vues). Révoquer supprime le rôle.
- **API** : `/api/v1/extraction/comptes-odbc` (liste, création), `/{nom}/renouvellement`, `/{nom}/revocation`, permission
  `extraction.odbc.gerer` ; mot de passe rendu une fois, `Cache-Control: no-store` ; gestes au journal de configuration (MT-05). Au
  plus 5 comptes actifs par tenant. Écran UI-100.
- **Exploitation** : le rôle qui migre doit pouvoir créer des rôles ; le port du SGBD reste fermé tant que l'organisme ne demande pas
  l'accès, puis s'ouvre aux seuls postes, en TLS ([guide](../exploitation/acces-odbc-rapports.md)).

## Réalisation (ST-70 d, SQL Server) — deux modes de compte
Décision du 15 décembre 2026 : l'organisme sera vraisemblablement sur Entra ID (Azure SQL) ; le compte ODBC doit y fonctionner et
respecter ses normes de sécurité, sans exclure une installation sans Entra ni la démonstration.

- **Mode ENTRA (production, par défaut)** : le pilote rattache au tenant une **identité Entra ID existante** (utilisateur ou groupe,
  par son nom d'utilisateur principal) ; la procédure `rattacher_identite` crée l'utilisateur de base `FROM EXTERNAL PROVIDER` et ne
  lui donne que l'appartenance à `pci_odbc`. Aucun secret ne transite par la plateforme ; authentification, MFA, accès conditionnel,
  expiration et révocation sont ceux d'Entra (Excel et Power BI s'y connectent par « Microsoft Entra ID »). Le motif du nom est
  vérifié avant l'instruction dynamique, qui le cite par `QUOTENAME`. Seul Azure SQL connaît `FROM EXTERNAL PROVIDER` : sur le
  conteneur d'essai, la procédure échoue et **rien n'est consigné** (essai automatisé), l'essai réel se fait sur Azure.
- **Mode MOT_DE_PASSE (démonstration, installation sans Entra)** : **utilisateur contenu** `odbc_<16 hex>` d'une base partiellement
  contenue (`CONTAINMENT = PARTIAL`, `docker/sqlserver/initialisation.sql`) : sans connexion d'instance, il n'atteint que la base
  `pci`. SQL Server n'admettant pas de hachage importé pour un utilisateur de base, le mot de passe généré (256 bits, Base64 URL) est
  remis **une seule fois**, sur la connexion TLS de l'API, à la procédure `creer_compte` qui en valide la forme ; le moteur n'en garde
  que le hachage. La forme de remise est une stratégie choisie par le moteur (`RemiseMotDePasseOdbc` : `RemiseScram` pour PostgreSQL,
  `RemiseEnClair` pour SQL Server). Le générateur garantit trois familles de caractères, exigence de la politique de complexité de
  SQL Server, qui refuse aussi un mot de passe contenant le nom du compte.
- **Isolation** : prédicats `securite.predicat_compte_odbc` (un compte ne voit que sa ligne) et `securite.predicat_rapports` (substitué
  au filtre des neuf tables lues par les vues) : une session ordinaire voit son tenant de session, un membre de `pci_odbc` le tenant de
  son compte **non révoqué**, jamais celui qu'il déclarerait par `sp_set_session_context`. `USER_NAME()` a la collation du catalogue
  d'une base contenue : la comparaison est faite dans celle de la base.
- **Procédures** `creer_compte`, `renouveler_compte` (mode MOT_DE_PASSE seul), `revoquer_compte` (supprime l'utilisateur),
  `rattacher_identite`, en `EXECUTE AS OWNER`, chacune dans sa propre transaction annulée entière à la moindre erreur. Un déclencheur
  supprime l'utilisateur d'un compte effacé par la destruction du tenant.
- **Pseudonyme** identique à PostgreSQL : `SHA2_256(sel ‖ identifiant en minuscules)`, en hexadécimal minuscule.
- **SAG** (authentification gouvernementale) ne s'applique pas à une connexion directe à un SGBD : elle fédère les applications web,
  dont la plateforme elle-même ; pour l'ODBC, la fédération passe par Entra ID.
- **Livré par ST-77** : rattachement d'une identité ENTRA depuis l'API (`POST …/comptes-odbc/identites-entra`) et l'écran UI-100.
  Les modes offerts sont une donnée d'installation (`pci.extraction.odbc.modes`), refusée au démarrage si ENTRA est configuré sur
  PostgreSQL. La révocation transmet le nom dans le corps (`POST …/comptes-odbc/revocation`), jamais dans l'URL : un nom ENTRA est
  une adresse professionnelle.
- **Concurrence** : les gestes sur les principaux (`CREATE USER`, `DROP USER`) sont sérialisés par un verrou applicatif. Ils se
  désignent victimes d'interblocage (`DEADLOCK_PRIORITY LOW`). Le verrou ne suffit pas : l'invalidation du cache de sécurité
  interbloque aussi des sessions étrangères aux comptes, sur des verrous de métadonnées (graphe d'interblocage relevé le
  15 décembre 2026). Le rejeu de la victime, d'abord propre à `TransactionDuTenant`, est généralisé à toute commande et toute
  requête par l'[ADR 0068](0068-rejeu-des-victimes-d-interblocage.md).

## Conséquences
- B.2.5 passe de « Oui, par une solution de rechange » à « Oui ».
- Les vues font partie du contrat de données : une colonne retirée est un changement cassant, signalé dans le registre des changements.
- Le chiffrement du nom et du NAM (ADR 0040) n'est pas affaibli : les vues n'exposent aucune donnée chiffrée.
- Une lecture ODBC échappe au journal des consultations de l'application (B.9.1) : elle ne porte sur aucune donnée nominative, et la
  connexion reste tracée par le SGBD.
- Le pseudonyme n'est pas celui des flux de l'API (ADR 0049), propre à chaque extraction : les deux canaux ne se relient pas.
- Ouvrir le port du SGBD aux postes est une décision d'exploitation propre à chaque organisme (B.10.11).
- L'archive du tenant (portabilité) exclut le sel des pseudonymes (`rapports_interne.sel_locataire`) : l'exporter permettrait de relier
  chaque pseudonyme à son patient et rendrait la pseudonymisation réversible hors de la plateforme.
- Mode MOT_DE_PASSE sur SQL Server : le mot de passe figure en paramètre de l'appel de procédure ; une trace étendue des appels RPC,
  réservée aux administrateurs du serveur, pourrait le voir. Risque résiduel accepté pour la démonstration et les installations sans
  Entra ; il n'existe pas en mode ENTRA, recommandé en production.
- La destruction d'un tenant (ADR 0017) supprime aussi les rôles de connexion de ses comptes encore actifs : un déclencheur sur
  `rapports_interne.compte_odbc` évite qu'un rôle orphelin garde son mot de passe.

## Options écartées
- **Accès aux tables** : exposerait les colonnes chiffrées et les identifiants, et ferait du schéma interne un contrat ; contraire à
  B.10.10 et à la réponse E-119 qui n'en demande pas tant.
- **Solution de rechange seule** : explicitement non retenue par E-118.

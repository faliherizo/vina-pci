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
- La destruction d'un tenant (ADR 0017) supprime aussi les rôles de connexion de ses comptes encore actifs : un déclencheur sur
  `rapports_interne.compte_odbc` évite qu'un rôle orphelin garde son mot de passe.

## Options écartées
- **Accès aux tables** : exposerait les colonnes chiffrées et les identifiants, et ferait du schéma interne un contrat ; contraire à
  B.10.10 et à la réponse E-119 qui n'en demande pas tant.
- **Solution de rechange seule** : explicitement non retenue par E-118.

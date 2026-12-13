# ADR 0064 — Accès ODBC en lecture à un schéma de rapports dé-identifié

- **Statut :** Proposé (13 décembre 2026, ST-74) · **Révise :** [ADR 0049](0049-extraction-excel-par-api-plutot-qu-odbc.md) ·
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

## Décision proposée
**Option 1.**
- Un schéma `rapports` de **vues** dé-identifiées par module (cas, portages, précautions, éclosions, expositions, dénominateurs,
  indicateurs) : aucune colonne de nom, de NAM, d'identifiant d'usager, de date de naissance complète ni de texte libre ; l'usager est
  représenté par un **pseudonyme stable par tenant** (empreinte HMAC à clé du tenant, non réversible), afin de compter et de relier les
  événements d'un même usager sans l'identifier.
- Un **compte ODBC par tenant**, créé par le pilote depuis la plateforme (`extraction.odbc.gerer`) : droit `SELECT` sur le seul schéma
  `rapports` ; le prédicat de sécurité du tenant (ADR 0063) lit le tenant lié au compte, jamais un paramètre fourni par le client.
  Mot de passe généré, montré une fois, révocable ; création, révocation et rotation journalisées (MT-05).
- Connexions et requêtes du compte tracées par l'audit du SGBD (SQL Server Audit) vers le SIEM (ADR 0042).
- La documentation de l'offre donne la chaîne ODBC et un classeur Excel d'exemple. Les flux de l'ADR 0049 restent offerts en complément
  (E-120 : Power Query autorisé, géré par une autre direction).

## Conséquences
- B.2.5 passe de « Oui, par une solution de rechange » à « Oui ».
- Les vues font partie du contrat de données : une colonne retirée est un changement cassant, signalé dans le registre des changements.
- Le chiffrement du nom et du NAM (ADR 0040) n'est pas affaibli : les vues n'exposent aucune donnée chiffrée.

## Options écartées
- **Accès aux tables** : exposerait les colonnes chiffrées et les identifiants, et ferait du schéma interne un contrat ; contraire à
  B.10.10 et à la réponse E-119 qui n'en demande pas tant.
- **Solution de rechange seule** : explicitement non retenue par E-118.

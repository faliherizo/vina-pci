# ST-77 — Comptes ODBC en identité Entra ID

| Épopée | Modules | Exigences |
|---|---|---|
| Extraction | `extraction` (comptes ODBC), client `extraction` | B.2.5, E-118, E-119 (addenda 05) ; B.10.11 ; ADR 0064, ADR 0063 |

## Récit
En tant que pilote d'un tenant hébergé sur Azure SQL, je veux donner l'accès ODBC aux rapports à une **identité Entra ID existante**
de mon organisme, afin que l'analyste se connecte depuis Excel ou Power BI avec son propre compte, sa MFA et l'accès conditionnel de
l'organisme, sans mot de passe géré par la plateforme.

## Validation au regard du besoin
- **B.2.5** demeure applicable (E-118) ; les extractions ne nécessitent pas de données nominatives (E-119) : les vues du schéma
  `rapports` sont inchangées.
- L'organisme sera vraisemblablement sur Entra ID (décision du 15 décembre 2026, ADR 0064) : un mot de passe de base, même généré et
  révocable, échappe à sa MFA, à son accès conditionnel et à la désactivation de l'employé qui part. Le mode ENTRA ne laisse aucun
  secret à la plateforme.
- SAG ne s'applique pas à une connexion directe à un SGBD ; la fédération passe par Entra ID.

## Déjà livré (ST-70 d, lot 13 b)
Procédure SQL Server `rapports_interne.rattacher_identite` (motif du nom, `FROM EXTERNAL PROVIDER`, appartenance à `pci_odbc` seule,
transaction annulée entière en cas d'échec), colonne `mode` de `rapports_interne.compte_odbc`, renouvellement refusé à un compte
ENTRA, révocation et destruction du tenant communes aux deux modes. Prouvé sur le conteneur SQL Server : refus d'un nom hors motif,
aucun compte consigné quand le serveur ne connaît pas Entra.

## Critères d'acceptation
| ID | Critère | Test |
|---|---|---|
| CA-1 | Le pilote (`extraction.odbc.gerer`) rattache une identité Entra (nom d'utilisateur principal ou nom de groupe) ; le compte apparaît en mode ENTRA, sans mot de passe rendu. Geste journalisé (MT-05). | domaine, gestionnaire, `ComptesOdbcContrat`, `ComptesOdbcControllerTest` |
| CA-2 | Un nom hors motif est refusé par un 400 RFC 9457 sur son champ, avant tout appel à la base. | `ValeursComptesOdbcTest`, `ComptesOdbcControllerTest` |
| CA-3 | Le mode offert dépend de la configuration de l'installation (`pci.extraction.odbc.modes`) : ENTRA seul en production Azure, MOT_DE_PASSE seul ailleurs ; aucune condition sur le moteur dans le code métier. | `ConfigurationExtraction`, `ComptesOdbcControllerTest` |
| CA-4 | Sur PostgreSQL, le mode ENTRA n'est pas offert (refus explicite, code stable). | `ComptesOdbcAdaptateurTest` |
| CA-5 | Le renouvellement n'est pas proposé pour un compte ENTRA ; la révocation l'est. | `ComptesOdbcContrat`, `PageComptesOdbc.test.tsx` |
| CA-6 | UI-100 : choix du mode dans la modale native, aide expliquant la connexion « Microsoft Entra ID » d'Excel ; axe-core à 0, 4 largeurs sans superposition. | E2E `st74-comptes-odbc` |
| CA-7 | Essai réel sur Azure SQL (identité de test du locataire Entra de Vina) : connexion depuis Excel, lecture du seul tenant, révocation effective. | procédure d'essai consignée dans le guide d'exploitation |

## Conception (à préciser à l'ouverture)
- `ModeCompteOdbc` (valeur du domaine) ; `CompteOdbc` porte son mode ; `IdentiteEntra` (objet valeur, motif du nom).
- Port `ComptesOdbc.rattacher(locataire, compte)` ; adaptateur par procédure stockée JPA, comme les autres gestes.
- `CompteOdbcVue` expose le mode ; OpenAPI mise à jour.

## Hors champ
- Création des identités dans Entra ID : faite par l'organisme.
- Mode MOT_DE_PASSE : inchangé (ST-74, ST-70 d).

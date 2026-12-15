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
| CA-1 | Le pilote (`extraction.odbc.gerer`) rattache une identité Entra (nom d'utilisateur principal ; les groupes sont hors champ) ; le compte apparaît en mode ENTRA, sans mot de passe rendu. Geste journalisé (MT-05). | domaine, gestionnaire, `ComptesOdbcContrat`, `ComptesOdbcControllerTest` |
| CA-2 | Un nom hors motif est refusé par un 400 RFC 9457 sur son champ, avant tout appel à la base. | `ValeursIdentiteEntraTest`, `ComptesOdbcControllerTest` |
| CA-3 | Le mode offert dépend de la configuration de l'installation (`pci.extraction.odbc.modes`) : ENTRA seul en production Azure, MOT_DE_PASSE seul ailleurs ; aucune condition sur le moteur dans le code métier. | `ConfigurationExtractionModesTest`, `GestionnairesComptesOdbcTest` |
| CA-4 | Sur PostgreSQL, le mode ENTRA n'est pas offert : démarrage refusé s'il est configuré, et adaptateur qui refuse (422, `extraction.compte-odbc-mode-non-offert`). | `ConfigurationExtractionModesTest`, `IdentitesEntraAdaptateurTest`, `ComptesOdbcControllerTest` |
| CA-5 | Le renouvellement n'est pas proposé pour un compte ENTRA ; la révocation l'est. | `GestionnairesComptesOdbcTest`, `PageComptesOdbc.test.tsx` |
| CA-6 | UI-100 : une modale native par mode offert (création à mot de passe, rattachement Entra), aide expliquant la connexion « Microsoft Entra ID » d'Excel ; axe-core à 0, 4 largeurs sans superposition. | E2E `st77-comptes-odbc`, `ecrans` |
| CA-7 | Essai réel sur Azure SQL (identité de test du locataire Entra de Vina) : connexion depuis Excel, lecture du seul tenant, révocation effective. | procédure d'essai consignée dans le guide d'exploitation |

## Réalisation (15 décembre 2026)
- **Domaine** : `ModeCompteOdbc` (MOT_DE_PASSE, ENTRA), `IdentiteEntra` (motif d'un nom d'utilisateur principal, 128 caractères au
  plus), `ModesComptesOdbc` (modes offerts, `exiger`) ; `NomCompteOdbc` admet `odbc_<16 hex>` ou un nom d'utilisateur principal.
  Exceptions à code stable : mode non offert (422), identité déjà rattachée (409), identité introuvable (422), renouvellement sans mot
  de passe (422).
- **Application** : `RattacherIdentiteEntraGestionnaire` (journalisé, `extraction.compte-odbc.rattacher`), port `IdentitesEntraOdbc` ;
  la création exige MOT_DE_PASSE, le rattachement ENTRA ; même plafond de comptes actifs pour les deux modes.
- **Configuration** : `pci.extraction.odbc.modes` (`PCI_ODBC_MODES`, défaut `MOT_DE_PASSE`). Sur PostgreSQL, ENTRA configuré refuse
  le démarrage ; l'adaptateur `IdentitesEntraIndisponiblesAdaptateur` refuse tout rattachement.
- **API** : `POST /api/v1/extraction/comptes-odbc/identites-entra` (201) ; la révocation devient
  `POST /api/v1/extraction/comptes-odbc/revocation` avec le nom **dans le corps** : un nom ENTRA est une adresse professionnelle, qui
  n'a pas sa place dans une URL (journaux d'accès). La liste expose le mode de chaque compte et les modes offerts.
- **Base** : colonne `mode` (PostgreSQL : contrainte MOT_DE_PASSE seul) ; SQL Server : procédure `rattacher_identite`. Les erreurs 2627
  et 2601 deviennent « déjà rattachée », 33130 (Azure) et 37525 (instance sans Entra) « introuvable ».
- **Concurrence (défaut trouvé par l'E2E)** : sur SQL Server, des gestes simultanés s'interbloquaient. `CREATE USER` et `DROP USER`
  invalident le cache de sécurité, dont la remise en cohérence prend des verrous de métadonnées. Correctifs :
  - les quatre procédures prennent un verrou applicatif exclusif (`sp_getapplock`) et se désignent victimes (`DEADLOCK_PRIORITY LOW`)
    plutôt qu'une requête clinique ;
  - les adaptateurs passent par `TransactionDuTenant`, qui rejoue jusqu'à trois fois une transaction victime d'un interblocage (1205,
    `40P01`).

  `ComptesOdbcConcurrenceSqlServerTest` le vérifie. Ce défaut existait depuis ST-70 d (lot 13 b).
- **Client** : colonne Mode, renouvellement réservé à MOT_DE_PASSE, modale `ModaleRattachementEntra`, chaîne de connexion
  `Authentication=ActiveDirectoryInteractive` remise au rattachement.

## Hors champ
- Création des identités dans Entra ID : faite par l'organisme.
- Mode MOT_DE_PASSE : inchangé (ST-74, ST-70 d).

# ST-29 — Historique des admissions chargé depuis un CSV décrit par le tenant

| Épopée | Modules | Exigences |
|---|---|---|
| Interopérabilité et migration | `integration` (lot de migration), client (`integration`) | EF-013, B.6.10, B.7.11 ; addenda 02, réponse 27 (B-27) |

## Récit
En tant qu'administratrice de la plateforme pour l'organisme, je veux charger l'extraction CSV de deux ans d'admissions fournie par
l'équipe de bases de données (Clinibase, Clinibase CI, SICHELD, depuis eClinibase), afin que les séjours historiques soient en place
avant le déploiement, sans conversion hors plateforme.

## Validation au regard du besoin
- **B-27** : « Les données seront fournies en fichier format CSV par notre équipe de bases de données. » Le lot de migration de
  ST-10 (ADR 0023) n'accepte que des messages HL7 et renvoyait la conversion hors plateforme : critère ◐.
- **B-30** : la fin d'une phase (et son paiement) exige « le chargement et la validation des données prévues ».
- Colonnes, encodage et découpage du CSV non décrits : Q-86. Le code ne fige aucune colonne (ADR 0005) : le tenant décrit le fichier
  à chaque chargement.

## Hypothèses (à confirmer : Q-86)
| ID | Hypothèse |
|---|---|
| H-1 | Une ligne par **mouvement** (admission, transfert, sortie, annulations, mise à jour), avec une ligne d'en-tête. |
| H-2 | Le fichier est en UTF-8 ou en Windows-1252 (choisi au chargement) ; séparateur `,`, `;`, tabulation ou `|`. |
| H-3 | Chaque ligne devient un message ADT HL7 rejoué par la réception courante (mêmes validations, correspondances, rapprochement des patients et exceptions que le flux) ; son identifiant de contrôle est la colonne désignée ou, à défaut, une empreinte stable de la ligne : recharger le même fichier ne crée aucun doublon. |
| H-4 | Les valeurs d'événement du fichier sont rapprochées des événements HL7 par le tenant (ex. `ADMISSION` → `A01`) ; une valeur non décrite rejette la ligne. |

## Règles vérifiables
1. `POST /api/v1/integration/connecteurs/{code}/lots` accepte `format: "CSV"` avec une description : séparateur, colonnes
   (événement, moment, dossier et visite obligatoires ; NAM, nom, prénom, naissance, sexe, unité, contrôle facultatifs), valeurs
   d'événement, formats de date. `format` absent : HL7, comme avant.
2. Description incomplète ou invalide → 400 sur le champ fautif (`description.colonnes`, `description.separateur`,
   `description.formatMoment`, `description.formatNaissance`).
3. En-tête sans une colonne décrite → 400 (`integration.csv.colonne-absente`).
4. Une ligne fautive (valeur obligatoire vide, date illisible, événement non décrit, séparateur HL7 dans une valeur) est rejetée
   avec son motif et repérée par `ligne-N` ; les autres lignes sont chargées.
5. Au plus 5 000 lignes par lot (comme ST-10) ; lot vide refusé.
6. Le rapport de réconciliation est celui des lots HL7 (lus, traités, sans effet, doublons, rejetés par cause).

## Critères d'acceptation
| ID | Critère |
|---|---|
| CA-1 | **Étant donné** un CSV d'une admission puis d'un transfert, décrit par le tenant, **lorsqu'il** est chargé, **alors** le séjour existe dans l'installation du connecteur et le rapport compte 2 traités. |
| CA-2 | **Étant donné** le même fichier rechargé, **alors** les lignes sont des doublons et rien n'est créé deux fois. |
| CA-3 | **Étant donné** une ligne à date illisible, **alors** seule cette ligne est rejetée, avec sa cause et `ligne-N`. |
| CA-4 | **Étant donné** l'écran de migration, **lorsque** le format CSV est choisi, **alors** la description des colonnes s'affiche avec des valeurs proposées (axe-core à 0, 4 largeurs). |

## Conception
- Domaine `integration` : `DescriptionCsv` (objet valeur validé), `ChampCsv`, `LectureCsv` (RFC 4180), `ConversionCsvAdt` (ligne → message
  ADT ou rejet motivé), `LigneCsv`.
- Application : `ChargerLotMigrationCommande` porte le format et la description ; le gestionnaire convertit puis rejoue.
- Client : format, encodage, description des colonnes (valeurs proposées) dans l'écran de migration (UI-59).
- [ADR 0023](../../../adr/0023-lots-de-migration-hl7.md) révisé le 1er décembre 2026.

## Reste après réponse du client
- Q-86 : encodage, découpage par séjour plutôt que par mouvement (une ligne → deux messages A01 et A03), colonnes réelles.
- Q-85 : reprise des données du système maison (B-28) ; même mécanisme, cibles PCI.

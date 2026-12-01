# ST-30 — Installation déterminée par message (flux d'admission consolidé)

| Épopée | Modules | Exigences |
|---|---|---|
| Interopérabilité | `integration` (connecteur, traitement ADT et ORU), `organisation` (port publié), client (`integration`) | B.7.2, B.7.5, B.7.14, EF-012 ; addenda 02, réponse 22 (B-22) |

## Récit
En tant qu'administratrice des interfaces, je veux qu'un même connecteur reçoive les admissions de plusieurs installations (flux
consolidé sous eClinibase, ou instance Clinibase qui dessert plusieurs hôpitaux), chaque message étant rattaché à l'installation qu'il
désigne, afin de ne pas exiger un flux distinct par installation.

## Validation au regard du besoin
- **B-22** : « Flux consolidé pour les systèmes d'admission (Clinibase CI, Clinibase MDAA, SICHELD, eRDV et Med-Urge) sous eClinibase ou
  distinct, à votre convenance. » Un connecteur est aujourd'hui rattaché à **une** installation : un flux consolidé ne se reçoit pas.
- **A-17** : une vingtaine d'installations ; un connecteur par installation et par système multiplierait les connecteurs et les flux à
  configurer côté ESV2.

## Hypothèses (à confirmer : Q-87)
| ID | Hypothèse |
|---|---|
| H-1 | L'établissement est porté par `PV1-3.4` (établissement du lieu assigné) ; absent, l'installation du connecteur s'applique. `MSH-4` n'est pas lu : dans un flux consolidé, il désigne l'émetteur (eClinibase), pas l'installation. |
| H-2 | Le code d'établissement reçu est le **code de l'installation** dans le tenant (comme le code d'unité est celui de l'unité, ST-01). |
| H-3 | Le mode est choisi par connecteur (« installation déterminée par message », désactivé par défaut) : un connecteur existant garde son comportement. |

## Règles vérifiables
1. Connecteur créé avec `installationParMessage: true` : son installation reste obligatoire ; elle sert aux messages qui ne
   désignent aucun établissement.
2. Message ADT ou ORU reçu par un tel connecteur : installation = installation du tenant dont le code est `PV1-3.4`.
3. Code d'établissement présent mais inconnu du tenant : message en exception `integration.installation-inconnue` (jamais rattaché à
   une autre installation).
4. Unité, séjour et contexte clinique sont cherchés dans l'installation ainsi déterminée.
5. Connecteur sans l'option : comportement inchangé (installation du connecteur).

## Critères d'acceptation
| ID | Critère |
|---|---|
| CA-1 | **Étant donné** un connecteur consolidé et deux installations HULL et GATINEAU, **lorsque** une admission `PV1-3.4 = GATINEAU` est reçue, **alors** le séjour est ouvert à Gatineau. |
| CA-2 | **Étant donné** un code d'établissement inconnu, **alors** le message est en exception avec le motif `integration.installation-inconnue`. |
| CA-3 | **Étant donné** un connecteur sans l'option, **alors** `PV1-3.4` est ignoré. |
| CA-4 | **Étant donné** l'écran des connecteurs, **alors** la case « Installation déterminée par message » se coche à la création (axe-core à 0). |

## Conception
- `organisation` : `RepertoireInstallations.parCode`.
- `integration` : `ParametresConnecteur.estInstallationParMessage`, colonne `integration.connecteur.installation_par_message`
  (changeset), `MessageAdt.Visite.etablissement` et établissement des ORU (`PV1-3.4`), résolution dans les traitements ADT et ORU.
- Client : case de la modale de création de connecteur ; colonne de la liste.

## Reste après réponse du client
- Q-87 : champ réellement porteur de l'établissement et codes utilisés ; une table de correspondance si les codes diffèrent de ceux
  des installations.

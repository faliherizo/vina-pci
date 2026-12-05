# ADR 0047 — Vue consolidée d'un dossier survivant par un port publié d'équivalences de dossiers

- **Statut :** Accepté (4 décembre 2026) · **Story :** [ST-38 b](../SQO-2627-034-L_Dossier_Analyse/05_stories/ST-38/02_story_et_analyse_b.md)
- **Complète :** [ADR 0041](0041-fusion-de-dossiers-sans-deplacement.md) (fusion sans déplacement), [ADR 0004](0004-multi-locataire-base-partagee-rls.md)
  (multi-tenant), [ADR 0039](0039-persistance-portable-entre-sgbd.md) (portabilité)

## Contexte
ST-38 a applique la fusion `A40` **sans déplacer** les données (ADR 0041). Les séjours, précautions, portages, expositions, cas,
résultats et décès d'un dossier absorbé restent rattachés à lui. La fusion est donc réversible, et une défusion ne réécrit rien.

En contrepartie, la fiche du dossier survivant **sous-déclare** le passé du patient. Un portage de BMR porté par l'ancien dossier
n'y figure pas, alors que c'est précisément ce que la conseillère PCI doit voir à l'admission. La réponse 76 de l'addenda 03
demande de « consolider le patient ».

Trois contraintes encadrent la solution :
- **Isolation des modules** (règle 5) : seul `patient` connaît les fusions. Les autres modules ne lisent ni ses tables ni ses
  entités.
- **Réversibilité** : une défusion doit retirer d'elle-même les données de l'ancien absorbé.
- **Traçabilité** : une donnée d'un dossier absorbé ne doit jamais paraître saisie sur le survivant.

## Options
1. **Déplacer les données au survivant lors de la fusion** (réécrire `patient_id` dans chaque module). Écartée :
   - contraire à l'ADR 0041 ; la défusion devrait retrouver et remettre chaque ligne, ce qui est irréversible en pratique ;
   - le dossier d'origine se perd, et la preuve avec lui ;
   - chaque module devrait s'abonner à la fusion et écrire dans ses tables, avec autant de points de défaillance.
2. **Consolider dans le client** : le client lit les fusions, puis appelle chaque section pour chaque dossier. Écartée :
   - la pagination côté serveur devient fausse, puisque chaque dossier est paginé séparément ;
   - le nombre de requêtes croît comme N dossiers × 7 sections ;
   - la règle de réunion (chaînage, fusions défaites) serait recodée dans le client.
3. **Vue SQL transversale** joignant `patient.fusion` aux tables des autres modules. Écartée :
   - viole l'isolation des modules (règle 5) et la résidence des tables ;
   - ajoute du SQL natif hors `commun.infrastructure.sgbd` (ADR 0039).
4. **Consolidation symétrique** : la fiche d'un dossier absorbé montrerait aussi les données du survivant. Écartée : la fiche
   d'un absorbé renvoie au survivant (ST-38 a, R-6) ; deux vues consolidées concurrentes brouilleraient la référence.
5. **Port publié d'équivalences, lu par chaque module** à sa lecture « par patient ».

## Décision
**Option 5.**
- **Port publié** `patient.application.port.EquivalencesPatients` :
  - signature `List<String> dossiersReunis(LocataireId, String patient)`, en types neutres (UUID textuels) ;
  - rend le dossier demandé **en tête**, puis chaque dossier qu'il a absorbé par une fusion **active**, chaînage compris
    (parcours en largeur, plus ancienne fusion d'abord) ;
  - ne remonte jamais vers le survivant d'un dossier absorbé ;
  - un dossier inconnu ou d'un autre tenant ne réunit que lui-même. La lecture du module répond ensuite 404, comme avant.
- **Règle de réunion dans le domaine `patient`** : service pur `ReunionDossiers`, sur `FusionRepository#absorbesActifs`.
  - Le service porte une borne de 64 générations, comme `ResolutionSurvivant`. Une chaîne plus longue ne peut venir que d'une
    donnée corrompue et interrompt la lecture.
  - Les doublons sont écartés.
- **Côté consommateur** (`parcours`, `precaution`, `alerte`, `exposition`, `mortalite`, `surveillance`, `laboratoire`) :
  - le gestionnaire de la lecture « par patient » reçoit le port ;
  - le port de lecture du module prend la **liste des dossiers** ;
  - la requête devient `patient_id IN (…)`, dérivée Spring Data ou JPQL : portable, sans SQL natif nouveau ;
  - la pagination reste côté serveur, sur l'ensemble consolidé ;
  - pour le **décès**, celui du survivant prime, sinon celui du premier dossier réuni qui en a un.
- **Dossier d'origine porté par chaque élément** : `patientId` est ajouté aux réponses qui ne l'avaient pas (séjour, précaution,
  portage, exposition, résultat).
  - Le client affiche la mention textuelle « Dossier d'origine : … (dossier absorbé) » et un lien vers ce dossier.
  - Les actions de modification ne sont pas proposées dans la vue consolidée : elles se font depuis la fiche du dossier d'origine.
- **Aucune route, table ni changeset nouveau.** Les permissions des lectures sont inchangées.

## Conséquences
- **Réversible par construction.** La consolidation est calculée à chaque lecture à partir des fusions actives. Une défusion la
  défait sans aucune écriture dans les modules consommateurs.
- **Isolation préservée.** Les modules ne connaissent que le port publié et des UUID. La règle de réunion n'existe qu'à un endroit,
  et `ArchitectureTest` le garde.
- **Coût.** Chaque lecture « par patient » ajoute une lecture des fusions : une requête par génération, en pratique une ou deux,
  indexée sur `(locataire_id, survivant_id)`.
- **Changement d'API additif.** Le champ `patientId` est ajouté aux réponses ; aucun client existant n'est rompu.
- **Hors périmètre, même patron à appliquer.** Sont concernés les événements saisis, les contacts (ST-15), les dossiers de
  déclaration, les éclosions et les indicateurs agrégés. Ces derniers comptent toujours chaque dossier séparément sur la période
  antérieure à la fusion, conséquence déjà notée par l'ADR 0041.
- **Écritures sur une donnée d'un dossier absorbé** (lever, corriger, retirer) : elles restent faites depuis la fiche du dossier
  d'origine. Une écriture depuis la vue consolidée demanderait une décision distincte.

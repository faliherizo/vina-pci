# ADR 0046 — Chirurgien d'une intervention désigné par une valeur du référentiel du tenant

- **Statut :** Accepté (4 décembre 2026) · **Story :** [ST-37](../SQO-2627-034-L_Dossier_Analyse/05_stories/ST-37/01_story_et_analyse.md)
- **Complète :** [ADR 0033](0033-ventilation-par-intervention.md) (ventilation par intervention), [ADR 0005](0005-configuration-dynamique-par-catalogues.md)
  (configuration par catalogues)

## Contexte
La réponse C-71 (Q-79, addenda 03) accepte en phase 1 une **saisie** de l'intervention (type, chirurgien, date) pour produire les
taux d'infections de sites opératoires par chirurgien (A.1.7.3, A.4.7). ST-21 avait livré la ventilation, mais le chirurgien était
saisi en **texte libre** : un code et un nom tapés à chaque intervention, recopiés dans chaque exposition.

Ce choix pose trois problèmes :
- **Données non maîtrisées.** Une faute de frappe crée un chirurgien de plus et fractionne la ventilation. Deux noms pour un même
  code donnent un libellé arbitraire (`MAX(nom)`).
- **Renseignement nominatif dupliqué.** Le nom d'un professionnel est copié dans chaque exposition, sans source unique. Il ne peut
  être ni corrigé ni retiré d'un seul geste.
- **Écart avec ADR 0005.** Aucune liste fonctionnelle ne doit être figée ou improvisée : toute liste est une donnée du tenant,
  gérée par l'administrateur.

Il n'existe pas de référentiel des médecins dans la plateforme. Le médecin traitant de l'axe « médecin » (ST-16 b) est un code et
un nom **reçus de l'ADT** (PV1-7) et conservés sur le séjour. Ce n'est pas une liste gérée. En revanche, le référentiel générique
du tenant (ST-13 bis) offre déjà tout le nécessaire :
- des catalogues de valeurs (code unique, libellés fr-CA et en-CA, période d'effet, suspension, retrait) ;
- la **désignation d'un catalogue pour un rôle** défini par le code d'un module (`patient.sexe`, `parcours.specialite`…),
  journalisée comme configuration ;
- des correspondances par système source, qui serviront à l'interface GIC de la phase 2.

## Options
1. **Conserver la saisie libre (code et nom) de ST-21.** Écartée : données non maîtrisées, nom dupliqué dans chaque exposition,
   ventilation fragile.
2. **Choisir parmi les médecins vus dans les séjours ADT** (module `parcours`). Écartée :
   - ce n'est pas un référentiel, seulement les médecins traitants déjà reçus ; un chirurgien qui n'a jamais été médecin traitant
     d'un séjour n'y figure pas ;
   - les noms sont copiés des messages ;
   - le module `exposition` devrait lire le parcours de soins, sans port publié adéquat ;
   - l'option dépend de la qualité du flux ADT.
3. **Créer un référentiel dédié des professionnels** (nouveau module, numéro de permis, spécialité). Écartée pour la phase 1 :
   il duplique le référentiel générique (catalogues, vigueur, journal, correspondances). Ce serait un nouveau module, avec ses tables,
   ses écrans et sa sécurité, pour un besoin que C-71 limite à une saisie.
4. **Réutiliser le référentiel générique** : un catalogue du tenant désigné pour le rôle `exposition.chirurgien`. Le **code** de
   la valeur identifie le chirurgien ; son **libellé de référence (fr-CA)** donne son nom.

## Décision
**Option 4.**
- **Désignation.** Le tenant désigne son catalogue des chirurgiens par la route existante `POST /api/v1/referentiels/designations`
  (rôle `exposition.chirurgien`, permission `referentiel.administrer`). La désignation est journalisée comme configuration
  (`referentiel.designation.designer`). Aucune route nouvelle.
- **Déclaration.** La déclaration d'une exposition reçoit `chirurgienId` (identifiant d'une valeur), jamais un nom. Seule une
  valeur **en vigueur** du catalogue désigné est acceptée. Sinon, la demande est refusée sur le champ (`exposition.chirurgien-inconnu`).
  Sans catalogue désigné, aucun chirurgien n'est proposé ni accepté.
- **Conservation.** L'exposition conserve le **code** de la valeur, au plus 40 caractères, comme le référentiel. C'est la clé de
  ventilation, stable si le tenant renomme la valeur ; c'est aussi le code que transmettra GIC en phase 2.
  Le **nom n'est plus conservé** : la colonne `chirurgien_nom` est supprimée par un changeset nouveau
  (`exposition:004-chirurgien-du-referentiel`), avec les noms libres saisis sous ST-21.
  Cette perte est acceptée, car aucune installation ne tient de données réelles avant la mise en service : les seuls noms
  supprimés sont ceux de la démonstration et des essais. Le `--rollback` recrée la colonne vide, sans les noms. La revue
  d'architecture du 5 décembre 2026 a relevé cette limite. Une suppression de colonne sur une base en exploitation exigera
  d'abord une migration des valeurs vers le référentiel, par un changeset de données distinct.
- **Lecture.** Le nom est lu dans le catalogue à chaque lecture :
  - fiche du patient : `ListerExpositionsGestionnaire` ;
  - port publié `VentilationInterventions` : décoré par `NommageChirurgiensGestionnaire`, l'adaptateur SQL ne rendant que des codes.

  Les valeurs retirées restent lues, si bien que l'historique reste nommé. Un nom ne se traduit pas : on prend le libellé fr-CA,
  toujours exigé par le référentiel, à défaut le code.
- **Exposition et export.** La ventilation par chirurgien exige `analytique.ventiler-medecin`, comme l'axe « médecin » :
  - au gestionnaire, depuis ST-21 ;
  - dans `ReglesAccesAnalytique`, désormais, dès la couche HTTP.

  **Aucun export** ne lit la ventilation par intervention ni les chirurgiens. Ni l'export de cas, dé-identifié ou nominatif, ni le
  résultat agrégé ne le font, et `ExportsSansChirurgienArchitectureTest` le vérifie. Le nom d'un chirurgien ne figure donc que dans
  la fiche du patient (`exposition.lire`) et dans le tableau ventilé à l'écran (`analytique.ventiler-medecin`).

## Conséquences
- **Changement d'API.** La demande de déclaration perd `chirurgienCode` et `chirurgienNom` et reçoit `chirurgienId`. La réponse
  garde `chirurgienCode` et `chirurgienNom`, ce dernier lu dans le catalogue. Les paramètres d'exposition publient
  `catalogueChirurgiensId` et `chirurgiens`.
- **Interventions existantes (ST-21).** Elles gardent leur code. Elles sont nommées si le catalogue désigné contient ce code,
  sinon elles sont affichées par leur seul code. Aucune donnée client n'existe encore : la suppression des noms libres n'efface
  que des données de démonstration et d'essai.
- **Renommer ou retirer un chirurgien** se fait une seule fois, dans le référentiel, et vaut pour tout l'historique.
- **Phase 2 (GIC, Q-60).** Le code reçu d'un système source se traduit en valeur par les correspondances existantes
  (`ValeursCatalogue#resoudre`), sans changement du port.
- **Plus tard.** Le même catalogue pourra nommer l'axe « médecin » si le client le souhaite : correspondance des codes ADT. C'est
  hors périmètre ici.
- **Gestion des fiches.** Un véritable référentiel des professionnels (permis, spécialités, rattachements) reste possible. Il
  remplacerait la désignation du catalogue sans changer le port `VentilationInterventions`.

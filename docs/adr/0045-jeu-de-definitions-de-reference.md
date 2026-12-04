# ADR 0045 — Jeu de définitions de référence livré par l'éditeur, importé en brouillons

- **Statut :** Accepté (4 décembre 2026) · **Story :** [ST-31](../SQO-2627-034-L_Dossier_Analyse/05_stories/ST-31/01_story_et_analyse.md)

## Contexte
La réponse 38 de l'addenda 03 (C-32, C-80) précise que les définitions de surveillance de l'INSPQ (programmes SPIN) font foi et que
c'est le **fournisseur** qui les maintient dans la solution. Jusqu'ici, les définitions étaient des données du tenant, rédigées et
publiées par le pilote (ST-03, ADR 0005). Les valeurs référencées par une définition (programme, organismes, spécimens, types
d'exposition) sont elles aussi des catalogues du tenant, chacun avec ses identifiants.

## Options
1. **Définitions de plateforme partagées** par tous les tenants, en lecture seule. Contraire à l'ADR 0004 (toute donnée
   fonctionnelle porte un `LocataireId`) et à l'ADR 0005 ; le tenant perd la date d'effet et ne peut plus adapter une définition.
2. **Jeu de référence versionné, livré avec l'application, désignant les valeurs par leur code** ; chaque tenant le compare à ses
   définitions et l'importe en **brouillons** qu'il approuve par la publication existante.
3. **Téléversement du jeu par la console de l'éditeur** dans chaque tenant. Même résultat que l'option 2, avec une interface et un
   stockage de plus ; non demandé au dépôt.

## Décision
**Option 2.**
- Le jeu est une ressource JSON (révision, définitions, critères), lue au démarrage par `JeuDefinitionsReferenceAdaptateur`
  derrière le port `JeuDefinitionsReference`. Emplacement : `pci.surveillance.jeu-reference.emplacement` (par défaut la ressource
  du jar ; un fichier externe permet un correctif sans recompilation ; vide : aucun jeu). Un jeu illisible empêche le démarrage.
- Les valeurs sont désignées par leur **code** et traduites, au moment de la comparaison, dans les catalogues désignés du tenant.
  Un code introuvable rend la définition « à compléter » et la liste des codes manquants est affichée.
- États : nouvelle, à jour, modifiée, à compléter, brouillon en cours.
- L'import réutilise les gestionnaires de création et de rédaction (mêmes validations, même journal de configuration) ; l'auteur
  du brouillon est `editeur:inspq:<révision>`, ce qui laisse la publication à une autre personne (règle ST-03). Il est idempotent.

## Conséquences
- Aucune liste figée dans le code ; isolation des tenants inchangée ; la date d'effet reste une décision du tenant.
- L'éditeur s'engage à livrer une nouvelle révision à chaque révision de l'INSPQ. Le jeu versionné au dépôt est un **jeu
  d'exemple** (`exemple-2026-12`), marqué comme tel ; le contenu officiel est transcrit et validé par un conseiller PCI avant la
  mise en production.
- Un tenant dont les catalogues n'ont pas les codes de l'INSPQ doit les compléter avant l'import des définitions concernées.

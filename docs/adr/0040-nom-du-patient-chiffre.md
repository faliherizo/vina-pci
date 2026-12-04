# ADR 0040 — Nom du patient chiffré, recherche par empreinte du nom complet

- **Statut :** Accepté (4 décembre 2026, décision D-5) · **Complète :** [ADR 0006](0006-identifiants-patient-configurables.md) ·
  **Story :** [ST-39](../SQO-2627-034-L_Dossier_Analyse/05_stories/ST-39/01_story_et_analyse.md)

## Contexte
L'addenda 03 (réponse 63, notre Q-71) précise que le **nom** et le **NAM** doivent être **illisibles par les administrateurs**
(grille B.10.10). Le NAM et les autres identifiants sont déjà chiffrés (AES-GCM, clé dérivée par tenant, empreinte HMAC ; ADR 0006).
Le nom et le prénom étaient en clair dans `patient.patient`, avec une forme normalisée indexée (`text_pattern_ops`) qui servait la
recherche par **préfixe** (EF-020) et le tri par nom. Un administrateur de la base pouvait donc lire tous les noms.

## Options
1. **Garder le nom en clair** : non conforme à la réponse 63.
2. **Chiffrer le nom, recherche exacte par empreinte** : AES-GCM pour l'affichage, HMAC du nom normalisé pour la recherche ;
   la recherche par fragment disparaît.
3. **Chiffrer le nom, index aveugle de préfixes** (empreinte de chaque préfixe de 2 à n caractères) : garde la recherche par
   début de nom, mais une table de préfixes révèle la longueur des noms et facilite l'attaque par dictionnaire sur les préfixes courts.
4. **Chiffrement transparent de la base (TDE)** : n'empêche pas un administrateur connecté de lire les données ; non conforme.

## Décision
**Option 2** (décision de l'utilisateur, 4 décembre 2026).
- **Chiffrement** : `nom_chiffre`, `prenom_chiffre` en AES-256-GCM, clé dérivée par HKDF de la clé maîtresse, du tenant et du contexte
  `pci/nom-patient/chiffrement/v1` ; données associées = tenant + patient + champ, de sorte qu'un chiffré recopié sur un autre patient
  ou un autre tenant est refusé.
- **Recherche** : `empreinte_nom` = HMAC-SHA-256 du nom de famille normalisé (sans accents, majuscules), clé dérivée du contexte
  `pci/nom-patient/empreinte/v1`. La recherche porte sur le **nom de famille complet**, éventuellement avec la date de naissance
  (index `(locataire_id, empreinte_nom, id)`) ; accents, casse et espaces de bord sont ignorés.
- **Tri** : le nom ne se trie plus en base ; la recherche se trie par **création** (`-creation` par défaut) ou par date de naissance.
  L'export nominatif (ST-08), borné à 1 000 patients, trie après déchiffrement.
- **Port** : `ChiffrementNoms` (application) ; l'adaptateur unique `ChiffrementPatientAdaptateur` implémente aussi
  `ChiffrementIdentifiants` et partage la dérivation de clés.
- **Reprise** : les colonnes en clair deviennent facultatives ; la tâche planifiée `ChiffrementNomsPlanifieAdaptateur` chiffre les
  noms existants par lots, tenant par tenant, et vide les colonnes en clair (idempotente). D'ici son passage, une ligne non migrée est
  lue en clair. Un changeset ultérieur supprimera les colonnes `nom`, `prenom`, `nom_normalise` une fois toutes les installations
  migrées.
- **Persistance** : l'adaptateur de reprise est écrit en Spring Data JPA (`PatientJpa`, `PatientDepot`), conformément à l'ADR 0039.

## Conséquences
- **Positives** : B.10.10 satisfait pour le nom ; une copie de la base ne révèle aucun nom sans les clés du coffre ; même mécanisme
  que les identifiants (une seule gestion de clés).
- **Négatives** : plus de recherche par début de nom (une conseillère doit saisir le nom complet) ; plus de tri alphabétique de la
  liste paginée ; un nom mal orthographié n'est pas trouvé (la recherche par identifiant reste le moyen sûr).
- **Risques** : l'empreinte d'un nom très courant reste exposée à une attaque par dictionnaire si la clé d'empreinte fuit ; la clé
  est gardée au coffre et distincte de la clé de chiffrement. La rotation des clés suit l'ADR 0006.
- **Question au client** : Q-25 / Q-71 (clé gérée par l'organisme, BYOK) reste ouverte.

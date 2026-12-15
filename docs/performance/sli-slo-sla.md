# SLI, SLO et SLA — plateforme PCI

> **Statut : proposition à valider par Santé Québec Outaouais** (ENF-017, ENF-031). Le Devis fixe les niveaux de service du soutien
> (annexe 5) mais aucun objectif de performance ni de disponibilité : ceux-ci sont proposés par l'éditeur.

## 1. Indicateurs (SLI)

| SLI | Mesure | Source |
|---|---|---|
| Latence | p95 et p99 de `http.server.requests` par route et par tenant | Micrometer (actuator, non exposé publiquement) |
| Erreurs | Taux de réponses 5xx par route | Micrometer |
| Disponibilité | Part des minutes où la sonde `/actuator/health` répond 200 | Supervision externe |

## 2. Classes d'opération

| Classe | Nature | SLO p95 | SLO p99 | SLA (contractuel proposé) |
|---|---|---:|---:|---|
| L1 | Lecture unitaire (fiche, démasquage) | 150 ms | 400 ms | p95 ≤ 300 ms |
| L2 | Liste, recherche paginée, référentiel borné | 300 ms | 800 ms | p95 ≤ 600 ms |
| E1 | Écriture (création, activation) | 500 ms | 1 s | p95 ≤ 1 s |
| T1 | Traitement analytique borné (simulation d'une définition, export) | 5 s | 10 s | p95 ≤ 10 s |
| T1 | Traitement lourd (export, calcul d'indicateurs) | 2 s | 5 s | p95 ≤ 4 s |
| X1 | Export complet en flux (portabilité, MT-09 a) : premier octet, puis débit proportionnel au volume | 2 s | 5 s | archive d'un tenant de 500 000 patients ≤ 15 min (à mesurer) |

Disponibilité : SLO 99,9 % mensuel (heures 7 h–19 h), SLA proposé 99,5 %. Erreurs 5xx < 0,1 %.
Les SLO s'évaluent sur un jeu de données de **volume** (≥ 500 000 patients par tenant, 3 tenants), jamais sur une base vide.

## 3. Engagements par opération

Chaque opération de l'OpenAPI a une ligne ici : `EngagementsServiceDocumentationTest` échoue sinon.

| Opération | Classe | SLO p95 | Statut de mesure (p95 mesuré) |
|---|---|---:|---|
| `GET /api/v1/referentiels/types-identifiant` | L2 | 300 ms | 1 util. : 180 ms ✔ · nominal : 515 ms ✘ (poste saturé) |
| `POST /api/v1/referentiels/types-identifiant` | E1 | 500 ms | 1 util. : 186 ms ✔ · nominal : 950 ms ✘ (poste saturé) |
| `POST /api/v1/referentiels/types-identifiant/{id}/activation` | E1 | 500 ms | 1 util. : 241 ms ✔ · nominal : 910 ms ✘ (poste saturé) |
| `POST /api/v1/referentiels/types-identifiant/{id}/desactivation` | E1 | 500 ms | 1 util. : 210 ms ✔ · nominal : 960 ms ✘ (poste saturé) |
| `POST /api/v1/patients` | E1 | 500 ms | 1 util. : 266 ms ✔ · nominal : 1 387 ms ✘ (poste saturé) |
| `GET /api/v1/patients/{id}` | L1 | 150 ms | 1 util. : 146 ms ✔ · nominal : 552 ms ✘ (poste saturé) |
| `POST /api/v1/patients/recherches` | L2 | 300 ms | 1 util. : 172 ms ✔ · nominal : 642 ms ✘ (poste saturé) — était 22 s avant correctif |
| `POST /api/v1/patients/{id}/identifiants/{identifiantId}/demasquage` | E1 | 500 ms | 1 util. : 265 ms ✔ · nominal : 982 ms ✘ (poste saturé) |
| `GET /api/v1/patients/{id}/fusions` | L1 | 150 ms | à mesurer (ST-38, fin de semaine) — fusions où le patient est survivant ou absorbé, bornées à 200 |
| `POST /api/v1/patients/{id}/fusions/{fusionId}/defusion` | E1 | 500 ms | à mesurer (ST-38, fin de semaine) — défusion avec motif consigné |
| `GET /api/v1/parcours/sejours` | L2 | 300 ms | à mesurer (ST-16 a, fin de semaine) — séjours d'une installation, filtres et tri par durée |
| `GET /api/v1/patients/parametres` | L2 | 300 ms | à mesurer (ST-13 bis, fin de semaine) — catalogue des sexes et ses valeurs |
| `POST /api/v1/referentiels/designations` | E1 | 500 ms | à mesurer (ST-13 bis, fin de semaine) — catalogue désigné pour un rôle d'un module |
| `GET /api/v1/plateforme/locataires` | L2 | 300 ms | à mesurer (MT-01, filtres ST-65, fin de semaine) |
| `GET /api/v1/plateforme/locataires/{id}` | L1 | 150 ms | à mesurer (MT-01, fin de semaine) |
| `POST /api/v1/plateforme/locataires` | E1 | 500 ms | à mesurer (MT-01, fin de semaine) |
| `POST /api/v1/plateforme/locataires/{id}/suspension` | E1 | 500 ms | à mesurer (MT-01, fin de semaine) |
| `POST /api/v1/plateforme/locataires/{id}/reactivation` | E1 | 500 ms | à mesurer (MT-01, fin de semaine) |
| `GET /api/v1/acces/permissions` | L2 | 300 ms | à mesurer (MT-07, fin de semaine) |
| `GET /api/v1/acces/roles` | L2 | 300 ms | à mesurer (MT-07, fin de semaine) |
| `POST /api/v1/acces/roles` | E1 | 500 ms | à mesurer (MT-07, fin de semaine) |
| `PUT /api/v1/acces/roles/{id}` | E1 | 500 ms | à mesurer (ST-69, fin de semaine) |
| `POST /api/v1/acces/roles/{id}/retrait` | E1 | 500 ms | à mesurer (ST-69, fin de semaine) |
| `GET /api/v1/acces/utilisateurs` | L2 | 300 ms | à mesurer (MT-07, fin de semaine) |
| `POST /api/v1/acces/utilisateurs` | E1 | 500 ms | à mesurer (MT-07, fin de semaine) |
| `POST /api/v1/acces/utilisateurs/{id}/desactivation` | E1 | 500 ms | à mesurer (MT-07, fin de semaine) |
| `POST /api/v1/acces/utilisateurs/{id}/reactivation` | E1 | 500 ms | à mesurer (MT-07, fin de semaine) |
| `GET /api/v1/acces/utilisateurs/{id}/attributions` | L2 | 300 ms | à mesurer (MT-07, fin de semaine) |
| `POST /api/v1/acces/utilisateurs/{id}/attributions` | E1 | 500 ms | à mesurer (MT-07, fin de semaine) |
| `POST /api/v1/acces/utilisateurs/{id}/attributions/{attributionId}/retrait` | E1 | 500 ms | à mesurer (MT-07, fin de semaine) |
| `GET /api/v1/acces/utilisateurs/{id}/identites` | L2 | 300 ms | à mesurer (MT-12 a, fin de semaine) |
| `POST /api/v1/acces/utilisateurs/{id}/identites` | E1 | 500 ms | à mesurer (MT-12 a, fin de semaine) |
| `POST /api/v1/acces/utilisateurs/{id}/identites/{identiteId}/retrait` | E1 | 500 ms | à mesurer (MT-12 a, fin de semaine) |
| `POST /api/v1/acces/utilisateurs/{id}/invitation` | E1 | 500 ms | à mesurer (MT-12 a, fin de semaine) |
| `GET /api/v1/acces/session` | L1 | 150 ms | à mesurer (ST-25, fin de semaine) |
| `POST /api/v1/acces/session` | E1 | 500 ms | à mesurer (ST-25, fin de semaine) |
| `GET /api/v1/connexion/session` | L1 | 150 ms | à mesurer (ST-25, fin de semaine) — à chaque ouverture de session |
| `GET /api/v1/connexion/compte` | L1 | 150 ms | à mesurer (MT-12 a, fin de semaine) — au retour du fournisseur d'identité |
| `POST /api/v1/connexion/invitation` | E1 | 500 ms | à mesurer (MT-12 a, fin de semaine) |
| `GET /api/v1/connexion/organisations` | L1 | 150 ms | à mesurer (MT-12 b, fin de semaine) — public, débit limité par le client Web |
| `GET /api/v1/connexion/organisations/{code}` | L1 | 150 ms | à mesurer (MT-12 a, fin de semaine) — public, débit limité par le client Web |
| `GET /api/v1/installations` | L2 | 300 ms | 1 util. : 18 ms ✔ · nominal : 41 ms ✔ (MT-03) |
| `POST /api/v1/installations` | E1 | 500 ms | 1 util. : 20 ms ✔ · nominal : 45 ms ✔ (MT-03) |
| `POST /api/v1/installations/{id}/fermeture` | E1 | 500 ms | 1 util. : 29 ms ✔ · nominal : 71 ms ✔ (MT-03) |
| `GET /api/v1/installations/{id}/unites` | L2 | 300 ms | 1 util. : 27 ms ✔ · nominal : 68 ms ✔ (MT-03) |
| `POST /api/v1/installations/{id}/unites` | E1 | 500 ms | 1 util. : 31 ms ✔ · nominal : 76 ms ✔ (MT-03) |
| `GET /api/v1/installations/types` | L2 | 300 ms | 1 util. : 17 ms ✔ · nominal : 58 ms ✔ (MT-04) |
| `GET /api/v1/installations/parametres` | L2 | 300 ms | 1 util. : 26 ms ✔ · nominal : 76 ms ✔ (MT-04) |
| `POST /api/v1/installations/parametres` | E1 | 500 ms | 1 util. : 24 ms ✔ · nominal : 81 ms ✔ (MT-04) |
| `GET /api/v1/installations/clienteles` | L2 | 300 ms | à mesurer (ST-36 b, fin de semaine) — valeurs du catalogue désigné, au plus 200 |
| `POST /api/v1/installations/parametres/clienteles` | E1 | 500 ms | à mesurer (ST-36 b, fin de semaine) |
| `PUT /api/v1/installations/{id}/unites/{uniteId}/clientele` | E1 | 500 ms | à mesurer (ST-36 b, fin de semaine) — une lecture du catalogue désigné, une mise à jour |
| `GET /api/v1/referentiels/catalogues` | L2 | 300 ms | 1 util. : 14 ms ✔ · nominal : 37 ms ✔ (MT-04) |
| `POST /api/v1/referentiels/catalogues` | E1 | 500 ms | 1 util. : 14 ms ✔ · nominal : 40 ms ✔ (MT-04) |
| `PUT /api/v1/referentiels/catalogues/{id}` | E1 | 500 ms | à mesurer (MT-04 bis, fin de semaine) — libellés d'un catalogue |
| `GET /api/v1/referentiels/catalogues/{id}/valeurs` | L2 | 300 ms | 1 util. : 21 ms ✔ · nominal : 63 ms ✔ (MT-04) |
| `POST /api/v1/referentiels/catalogues/{id}/valeurs` | E1 | 500 ms | 1 util. : 20 ms ✔ · nominal : 66 ms ✔ (MT-04) |
| `PUT /api/v1/referentiels/catalogues/{id}/valeurs/{valeurId}` | E1 | 500 ms | 1 util. : 21 ms ✔ · nominal : 63 ms ✔ (MT-04) |
| `POST /api/v1/referentiels/catalogues/{id}/valeurs/{valeurId}/retrait` | E1 | 500 ms | 1 util. : 19 ms ✔ · nominal : 65 ms ✔ (MT-04) |
| `POST /api/v1/referentiels/catalogues/{id}/valeurs/{valeurId}/suspension` | E1 | 500 ms | à mesurer (MT-04 bis, fin de semaine) — suspension d'une valeur |
| `POST /api/v1/referentiels/catalogues/{id}/valeurs/{valeurId}/reactivation` | E1 | 500 ms | à mesurer (MT-04 bis, fin de semaine) — réactivation d'une valeur |
| `GET /api/v1/referentiels/catalogues/{id}/correspondances` | L2 | 300 ms | 1 util. : 94 ms ✔ · nominal : 157 ms ✔ (MT-04) |
| `POST /api/v1/referentiels/catalogues/{id}/correspondances` | E1 | 500 ms | 1 util. : 27 ms ✔ · nominal : 85 ms ✔ (MT-04) |
| `POST /api/v1/referentiels/catalogues/{id}/correspondances/{correspondanceId}/remplacement` | E1 | 500 ms | 1 util. : 29 ms ✔ · nominal : 85 ms ✔ (MT-04) |
| `GET /api/v1/referentiels/resolutions` | L1 | 150 ms | 1 util. : 11 ms ✔ · nominal : 37 ms ✔ (MT-04) |
| `POST /api/v1/integration/connecteurs/{code}/messages` | E1 | 500 ms | à mesurer (ST-01, fin de semaine) — chemin chaud de l’interface |
| `GET /api/v1/integration/connecteurs` | L2 | 300 ms | à mesurer (ST-01, fin de semaine) |
| `POST /api/v1/integration/connecteurs` | E1 | 500 ms | à mesurer (ST-01, fin de semaine) |
| `POST /api/v1/integration/connecteurs/{id}/desactivation` | E1 | 500 ms | à mesurer (ST-01, fin de semaine) |
| `POST /api/v1/integration/connecteurs/{id}/reactivation` | E1 | 500 ms | à mesurer (ST-01, fin de semaine) |
| `GET /api/v1/integration/ecouteurs` | L1 | 150 ms | à mesurer (ST-15, fin de semaine) — état en mémoire des écouteurs du tenant |
| `GET /api/v1/parcours/readmissions` | L2 | 300 ms | à mesurer (ST-18, fin de semaine) — séjours sortis d'une période d'au plus 366 jours, détail paginé ; ST-33 : + 1 lecture des types d'admission distincts (≤ 200) et 1 résolution de correspondance par type |
| `GET /api/v1/parcours/rendez-vous-attendus` | L2 | 300 ms | à mesurer (ST-51, fin de semaine) — une page de rendez-vous signalés à venir, index `(locataire_id, debut)`, filtrés par la portée ; un `SIU` reçu suit la ligne `POST …/messages` (+ 1 rapprochement, 2 lectures de statut, 1 écriture) |
| `GET /api/v1/evenements/rapport` | L2 | 300 ms | à mesurer (ST-19, fin de semaine) — événements d'un formulaire, d'une installation et d'une période d'au plus 366 jours ; répartition bornée à 200 valeurs, détail paginé |
| `GET /api/v1/evenements/alertes` | L1 | 150 ms | à mesurer (ST-23, fin de semaine) |
| `POST /api/v1/evenements/alertes` | E1 | 500 ms | à mesurer (ST-23, fin de semaine) |
| `GET /api/v1/mortalite/rapport` | L2 | 500 ms | à mesurer (ST-22, fin de semaine) — décès d'une période d'au plus 366 jours (≤ 5 000), cas des patients en une requête, statut de porteur pour la page seulement |
| Réception MLLP (trame → accusé, par écouteur) | E1 | 500 ms | à mesurer (ST-15) — métriques `pci.mllp.messages` et `pci.mllp.connexions` ; tir TCP à outiller |
| `GET /api/v1/integration/exceptions` | L2 | 300 ms | à mesurer (ST-01, fin de semaine) |
| `GET /api/v1/patients/{id}/sejours` | L2 | 300 ms | à mesurer (ST-01, fin de semaine) |
| `GET /api/v1/patients/{id}/resultats` | L2 | 300 ms | à mesurer (ST-01 bis, fin de semaine) |
| `GET /api/v1/laboratoire/parametres` | L2 | 300 ms | à mesurer (ST-01 bis, fin de semaine) |
| `POST /api/v1/laboratoire/parametres` | E1 | 500 ms | à mesurer (ST-01 bis, fin de semaine) |
| `GET /api/v1/patients/{id}/precautions` | L2 | 300 ms | à mesurer (ST-04, fin de semaine) |
| `POST /api/v1/patients/{id}/precautions` | E1 | 500 ms | à mesurer (ST-04, fin de semaine) |
| `POST /api/v1/patients/{id}/precautions/{precautionId}/levee` | E1 | 500 ms | à mesurer (ST-04, fin de semaine) |
| `GET /api/v1/precaution/parametres` | L2 | 300 ms | à mesurer (ST-04, fin de semaine) |
| `POST /api/v1/precaution/parametres` | E1 | 500 ms | à mesurer (ST-04, fin de semaine) |
| `GET /api/v1/surveillance/definitions` | L2 | 300 ms | à mesurer (ST-03, fin de semaine) |
| `POST /api/v1/surveillance/definitions` | E1 | 500 ms | à mesurer (ST-03, fin de semaine) |
| `POST /api/v1/surveillance/definitions/{id}/versions` | E1 | 500 ms | à mesurer (ST-03, fin de semaine) |
| `POST /api/v1/surveillance/definitions/{id}/publication` | E1 | 500 ms | à mesurer (ST-03, fin de semaine) |
| `GET /api/v1/surveillance/jeu-reference` | L2 | 300 ms | à mesurer (ST-31, fin de semaine) |
| `POST /api/v1/surveillance/jeu-reference/import` | T1 | 2 s | à mesurer (ST-31 : une création et une rédaction par définition importée) |
| `GET /api/v1/surveillance/definitions/{id}/versions/{numero}/simulation` | T1 | 5 s | à mesurer (ST-03, fin de semaine) — jusqu'à 10 000 résultats |
| `GET /api/v1/surveillance/parametres` | L2 | 300 ms | à mesurer (ST-03, fin de semaine) |
| `POST /api/v1/surveillance/parametres` | E1 | 500 ms | à mesurer (ST-03, fin de semaine) |
| `GET /api/v1/surveillance/cas` | L2 | 300 ms | à mesurer (ST-03, ST-02, fin de semaine) — registre paginé, filtre patient |
| `GET /api/v1/surveillance/cas/{id}` | L1 | 150 ms | à mesurer (ST-02, fin de semaine) — détail et ≤ 200 décisions |
| `POST /api/v1/surveillance/cas` | E1 | 500 ms | à mesurer (ST-02, fin de semaine) — déclaration manuelle |
| `POST /api/v1/surveillance/cas/{id}/correction` | E1 | 500 ms | à mesurer (ST-02, fin de semaine) |
| `POST /api/v1/surveillance/cas/{id}/decisions` | E1 | 500 ms | à mesurer (ST-02, fin de semaine) — verrou de ligne |
| `POST /api/v1/surveillance/parametres/workflow/catalogues` | E1 | 500 ms | à mesurer (ST-02, fin de semaine) |
| `POST /api/v1/surveillance/parametres/workflow/regles` | E1 | 500 ms | à mesurer (ST-02, fin de semaine) |
| `GET /api/v1/alertes` | L2 | 300 ms | à mesurer (ST-05, fin de semaine) — file paginée de la portée |
| `POST /api/v1/alertes/{id}/accuse` | E1 | 500 ms | à mesurer (ST-05, fin de semaine) |
| `GET /api/v1/alertes/parametres` | L2 | 300 ms | à mesurer (ST-05, fin de semaine) |
| `POST /api/v1/alertes/parametres` | E1 | 500 ms | à mesurer (ST-05, fin de semaine) |
| `GET /api/v1/alertes/contacts` | T1 | 2 s | à mesurer (ST-17, plan JMeter `st17`, fin de semaine) — co-présences par unité sur ≤ 90 jours, bornées à 500 |
| `POST /api/v1/alertes/contacts/suivis` | T1 | 2 s | à mesurer (ST-17, fin de semaine) — jusqu'à 200 portages dans une transaction |
| `GET /api/v1/surveillance/parametres/acquisition` | L2 | 300 ms | à mesurer (ST-17, fin de semaine) |
| `POST /api/v1/surveillance/parametres/acquisition` | E1 | 500 ms | à mesurer (ST-17, fin de semaine) |
| `GET /api/v1/patients/{patient}/portages` | L2 | 300 ms | à mesurer (ST-05, fin de semaine) |
| `POST /api/v1/patients/{patient}/portages` | E1 | 500 ms | à mesurer (ST-05, fin de semaine) |
| `POST /api/v1/patients/{patient}/portages/{portage}/levee` | E1 | 500 ms | à mesurer (ST-05, fin de semaine) |
| `GET /api/v1/eclosions` | L2 | 300 ms | à mesurer (ST-06, fin de semaine) — registre paginé de la portée |
| `GET /api/v1/eclosions/{id}` | L2 | 300 ms | à mesurer (ST-06, fin de semaine) — fiche, ligne du temps, courbe (≤ 1 000 cas) |
| `GET /api/v1/eclosions/signaux` | L2 | 500 ms | à mesurer (ST-06, fin de semaine) — calcul à la lecture, ≤ 2 000 cas récents |
| `POST /api/v1/eclosions` | E1 | 500 ms | à mesurer (ST-06, fin de semaine) |
| `POST /api/v1/eclosions/{id}/perimetre` | E1 | 500 ms | à mesurer (ST-06, fin de semaine) |
| `POST /api/v1/eclosions/{id}/cas` | E1 | 500 ms | à mesurer (ST-06, fin de semaine) |
| `POST /api/v1/eclosions/{id}/cloture` | E1 | 500 ms | à mesurer (ST-06, fin de semaine) |
| `GET /api/v1/eclosions/parametres` | L2 | 300 ms | à mesurer (ST-06, fin de semaine) |
| `POST /api/v1/eclosions/parametres/catalogues` | E1 | 500 ms | à mesurer (ST-06, fin de semaine) |
| `POST /api/v1/eclosions/parametres/signaux` | E1 | 500 ms | à mesurer (ST-06, fin de semaine) |
| `GET /api/v1/patients/{patient}/expositions` | L2 | 300 ms | à mesurer (ST-03 bis, fin de semaine) |
| `POST /api/v1/patients/{patient}/expositions` | E1 | 500 ms | à mesurer (ST-03 bis, fin de semaine) |
| `POST /api/v1/patients/{patient}/expositions/{exposition}/retrait` | E1 | 500 ms | à mesurer (ST-03 bis, fin de semaine) |
| `GET /api/v1/patients/{patient}/deces` | L2 | 300 ms | à mesurer (ST-22, fin de semaine) |
| `POST /api/v1/patients/{patient}/deces` | E1 | 500 ms | à mesurer (ST-22, fin de semaine) |
| `POST /api/v1/patients/{patient}/deces/{deces}/retrait` | E1 | 500 ms | à mesurer (ST-22, fin de semaine) |
| `POST /api/v1/patients/{patient}/deces/{deces}/complement` | E1 | 500 ms | à mesurer (ST-34, fin de semaine) — cause et imputabilité saisies, la date reçue de l'ADT reste |
| `GET /api/v1/expositions/denominateurs` | L2 | 500 ms | à mesurer (ST-03 bis, fin de semaine) — agrégats SQL, période ≤ 366 jours |
| `GET /api/v1/expositions/parametres` | L2 | 300 ms | à mesurer (ST-03 bis, fin de semaine) |
| `POST /api/v1/expositions/parametres/catalogue` | E1 | 500 ms | à mesurer (ST-03 bis, fin de semaine) |
| `POST /api/v1/expositions/parametres/denombrements` | E1 | 500 ms | à mesurer (ST-03 bis, fin de semaine) |
| `GET /api/v1/analytique/indicateurs` | L2 | 300 ms | à mesurer (ST-08, fin de semaine) |
| `POST /api/v1/analytique/indicateurs` | E1 | 500 ms | à mesurer (ST-08, fin de semaine) |
| `POST /api/v1/analytique/indicateurs/{id}/revision` | E1 | 500 ms | à mesurer (ST-08, fin de semaine) |
| `GET /api/v1/analytique/indicateurs/{id}/resultat` | T1 | 2 s | à mesurer (ST-08, fin de semaine) — agrégats SQL, période ≤ 366 jours |
| `GET /api/v1/analytique/indicateurs/{id}/resultat/export` | T1 | 2 s | à mesurer (ST-08, fin de semaine) ; PDF compris (ST-08 bis) |
| `GET /api/v1/analytique/courbe` | T1 | 2 s | à mesurer (ST-08, fin de semaine) — agrégats SQL par jour |
| `GET /api/v1/analytique/courbe/comparaison` | T1 | 2 s | à mesurer (ST-35, fin de semaine) — agrégats SQL par jour : 2 lectures (année précédente) ou une par installation (au plus 6) |
| `GET /api/v1/analytique/indicateurs/{id}/resultat/ventilation` | T1 | 2 s | à mesurer (ST-16 b, fin de semaine) — cas par séjour (SQL), attributs d'au plus 20 000 séjours, 14 calculs pour un exercice ; axe `MISSION` (ST-36) : un taux ST-08 par installation de la portée (au plus 199, sinon 422) |
| `GET /api/v1/analytique/indicateurs/{id}/resultat/ventilation/periodes` | T1 | 5 s | à mesurer (ST-27, fin de semaine) — ventilation de l'axe sur l'exercice puis sur chaque période : au plus 14 ventilations (axe `MISSION` : jusqu'à 14 × 199 taux d'installation) |
| `GET /api/v1/analytique/tranches-age` | L2 | 300 ms | à mesurer (ST-36 b, fin de semaine) — une ligne par tenant |
| `POST /api/v1/analytique/tranches-age` | E1 | 500 ms | à mesurer (ST-36 b, fin de semaine) — au plus 12 bornes |
| `GET /api/v1/analytique/exercices` | L2 | 300 ms | à mesurer (ST-16 b, fin de semaine) — au plus 100 exercices |
| `POST /api/v1/analytique/exercices` | E1 | 500 ms | à mesurer (ST-16 b, fin de semaine) |
| `GET /api/v1/analytique/exercices/generation` | L2 | 300 ms | à mesurer (ST-16 b, fin de semaine) — calcul pur, sans lecture |
| `POST /api/v1/analytique/exports/cas` | T1 | 2 s | à mesurer (ST-08, fin de semaine) — au plus 1 000 cas ; PDF balisé compris (ST-08 bis, JMeter st08bis) |
| `GET /api/v1/analytique/parametres` | L2 | 300 ms | à mesurer (ST-08, fin de semaine) |
| `GET /api/v1/analytique/flux/cas` | T1 | 2 s | nominal (10 fils, 120 s, `st45.jmx`, 6 déc. 2026) : 91 ms ✔, p99 146 ms, 0 % 5xx — flux CSV dé-identifié lu par Excel ou Power BI (ADR 0049) : mêmes bornes que l'export des cas (≤ 1 000 cas), plus une vérification de clé (une lecture et une mise à jour par requête) |
| `GET /api/v1/analytique/flux/indicateurs/{id}` | T1 | 2 s | à mesurer (ST-45, fin de semaine) — résultat agrégé en CSV, mêmes bornes que `resultat/export` |
| `GET /api/v1/extraction/cles` | L2 | 300 ms | nominal (`st45.jmx`, 6 déc. 2026) : 61 ms ✔ — clés de la personne, paginées (index `locataire_id, proprietaire, emise_le`) |
| `POST /api/v1/extraction/cles` | E1 | 500 ms | nominal (`st45.jmx`, 6 déc. 2026) : 72 ms ✔ — un tirage aléatoire, une empreinte, une insertion |
| `POST /api/v1/extraction/cles/{cle}/revocation` | E1 | 500 ms | nominal (`st45.jmx`, 6 déc. 2026) : 70 ms ✔ |
| `GET /api/v1/extraction/comptes-odbc` | L2 | 300 ms | à mesurer (ST-74) — au plus 5 comptes actifs, index de la clé primaire `(locataire_id, nom_role)` |
| `POST /api/v1/extraction/comptes-odbc` | E1 | 500 ms | à mesurer (ST-74) — dérivation SCRAM (PBKDF2, 4 096 itérations), `CREATE ROLE`, deux insertions |
| `POST /api/v1/extraction/comptes-odbc/{nom}/renouvellement` | E1 | 500 ms | à mesurer (ST-74) — dérivation SCRAM, `ALTER ROLE` |
| `POST /api/v1/extraction/comptes-odbc/revocation` | E1 | 500 ms | à mesurer (ST-77) — nom dans le corps ; `DROP ROLE` ou `DROP USER`, une mise à jour ; rejouée si interblocage |
| `POST /api/v1/extraction/comptes-odbc/identites-entra` | E1 | 800 ms | à mesurer sur Azure SQL (ST-77) — `CREATE USER FROM EXTERNAL PROVIDER` (résolution dans Entra ID), une insertion |
| `GET /api/v1/audit/configuration` | L2 | 300 ms | à mesurer (MT-05, fin de semaine) |
| `GET /api/v1/audit/configuration/versions` | L2 | 300 ms | à mesurer (MT-05, fin de semaine) |
| `GET /api/v1/audit/configuration/verification` | T1 | 2 s | à mesurer (MT-05, fin de semaine) — chaîne entière, par pages de 100 |
| `POST /api/v1/audit/configuration/exports` | T1 | 2 s | à mesurer (MT-05, fin de semaine) — au plus 10 000 entrées |
| `GET /api/v1/configuration/session` | L1 | 150 ms | à mesurer (MT-06 a, fin de semaine) — à chaque ouverture de l'application |
| `GET /api/v1/configuration/aides/{cle}` | L1 | 150 ms | à mesurer (MT-11, fin de semaine) — un complément par écran |
| `GET /api/v1/configuration/aides` | L2 | 300 ms | à mesurer (MT-11, fin de semaine) — au plus 200 compléments |
| `POST /api/v1/configuration/aides/{cle}` | E1 | 500 ms | à mesurer (MT-11, fin de semaine) |
| `POST /api/v1/configuration/aides/{cle}/retrait` | E1 | 500 ms | à mesurer (MT-11, fin de semaine) |
| `GET /api/v1/configuration/tableau-de-bord` | L1 | 150 ms | à mesurer (MT-06 a, fin de semaine) |
| `POST /api/v1/configuration/tableau-de-bord` | E1 | 500 ms | à mesurer (MT-06 a, fin de semaine) |
| `GET /api/v1/configuration/formulaires` | L2 | 300 ms | à mesurer (MT-06 b, fin de semaine) |
| `POST /api/v1/configuration/formulaires` | E1 | 500 ms | à mesurer (MT-06 b, fin de semaine) |
| `POST /api/v1/configuration/formulaires/{id}/brouillon` | E1 | 500 ms | à mesurer (MT-06 b, fin de semaine) |
| `POST /api/v1/configuration/formulaires/{id}/publication` | E1 | 500 ms | à mesurer (MT-06 b, fin de semaine) |
| `GET /api/v1/evenements/formulaires` | L2 | 300 ms | à mesurer (MT-06 b, fin de semaine) |
| `GET /api/v1/patients/{patient}/evenements` | L2 | 300 ms | à mesurer (MT-06 b, fin de semaine) |
| `POST /api/v1/patients/{patient}/evenements` | E1 | 500 ms | à mesurer (MT-06 b, fin de semaine) |
| `GET /api/v1/notifications` | L2 | 300 ms | à mesurer (MT-08 a, fin de semaine) |
| `GET /api/v1/notifications/destinataires` | L1 | 150 ms | à mesurer (MT-08 a, fin de semaine) |
| `POST /api/v1/notifications/destinataires` | E1 | 500 ms | à mesurer (MT-08 a, fin de semaine) |
| `GET /api/v1/notifications/avis` | L2 | 300 ms | à mesurer (ST-32, fin de semaine) — avis visibles du lecteur, paginés |
| `GET /api/v1/notifications/avis/non-lus` | L1 | 150 ms | à mesurer (ST-32, fin de semaine) — compteur relu toutes les 2 minutes par chaque session |
| `POST /api/v1/notifications/avis/{id}/lecture` | E1 | 500 ms | à mesurer (ST-32, fin de semaine) |
| `POST /api/v1/notifications/avis/lecture` | E1 | 500 ms | à mesurer (ST-32, fin de semaine) — tout marquer comme lu |
| `GET /api/v1/notifications/parametres` | L1 | 150 ms | à mesurer (ST-32, fin de semaine) |
| `POST /api/v1/notifications/parametres` | E1 | 500 ms | à mesurer (ST-32, fin de semaine) — canal courriel du tenant |
| `GET /api/v1/retention/politique` | L1 | 150 ms | à mesurer (MT-08 b, fin de semaine) |
| `POST /api/v1/retention/politique` | E1 | 500 ms | à mesurer (MT-08 b, fin de semaine) |
| `GET /api/v1/retention/purges` | L2 | 300 ms | à mesurer (MT-08 b, fin de semaine) |
| `GET /api/v1/retention/dispositions` | L2 | 300 ms | à mesurer (MT-08 c, fin de semaine) — page de demandes |
| `POST /api/v1/retention/dispositions` | E1 | 500 ms | à mesurer (MT-08 c, fin de semaine) |
| `POST /api/v1/retention/dispositions/{id}/approbation` | T1 | 2 s | à mesurer (MT-08 c, fin de semaine) — au plus 20 lots de 1 000 archives |
| `GET /api/v1/retention/archives` | L2 | 300 ms | à mesurer (MT-08 c, fin de semaine) — page sans contenu |
| `GET /api/v1/retention/archives/{id}` | L2 | 300 ms | à mesurer (MT-08 c, fin de semaine) |
| `POST /api/v1/portabilite/exports` | X1 | premier octet 2 s ; débit à mesurer | à mesurer (MT-09 a, fin de semaine) |
| `GET /api/v1/portabilite/exports` | L2 | 300 ms | à mesurer (MT-09 a, fin de semaine) |
| `POST /api/v1/plateforme/locataires/{id}/destruction` | E1 | 500 ms | à mesurer (MT-09 b, fin de semaine) |
| `POST /api/v1/plateforme/locataires/{id}/destruction/approbation` | X1 | transaction proportionnelle au volume du tenant | à mesurer hors heures (MT-09 b) |
| `GET /api/v1/plateforme/locataires/{id}/destruction` | L1 | 150 ms | à mesurer (MT-09 b, fin de semaine) |
| `GET /api/v1/audit/consultations` | L2 | 300 ms | à mesurer (MT-09 c, fin de semaine) |
| `GET /api/v1/audit/isolement` | L2 | 300 ms | à mesurer (MT-09 c, fin de semaine) |
| `POST /api/v1/audit/preuves` | T1 | 5 s | à mesurer (MT-09 c, fin de semaine) |
| `GET /api/v1/securite/seuils` | L1 | 150 ms | à mesurer (ST-12 a, fin de semaine) |
| `POST /api/v1/securite/seuils` | E1 | 500 ms | à mesurer (ST-12 a, fin de semaine) |
| `GET /api/v1/securite/evenements` | L2 | 300 ms | à mesurer (ST-12 a, fin de semaine) |
| `GET /api/v1/securite/evenements/{id}` | L1 | 150 ms | à mesurer (ST-12 a, fin de semaine) |
| `POST /api/v1/securite/evenements/{id}/rubriques` | E1 | 500 ms | à mesurer (ST-12 a, fin de semaine) |
| `POST /api/v1/securite/evenements/{id}/cloture` | E1 | 500 ms | à mesurer (ST-12 a, fin de semaine) |
| `GET /api/v1/transmissions` | L2 | 300 ms | à mesurer (ST-07 a ; filtres statut et destination, ST-76 ; fin de semaine) |
| `GET /api/v1/transmissions/designation` | L1 | 150 ms | à mesurer (ST-07 a, fin de semaine) |
| `POST /api/v1/transmissions/designation` | E1 | 500 ms | à mesurer (ST-07 a, fin de semaine) |
| `POST /api/v1/transmissions/{id}/saisie` | E1 | 500 ms | à mesurer (ST-76, fin de semaine) |
| `GET /api/v1/plateforme/locataires/{id}/modules` | L1 | 150 ms | à mesurer (MT-10 a, fin de semaine) |
| `POST /api/v1/plateforme/locataires/{id}/modules` | E1 | 500 ms | à mesurer (MT-10 a, fin de semaine) |
| `GET /api/v1/plateforme/locataires/{id}/fournisseur-identite` | L1 | 150 ms | à mesurer (MT-12 a, fin de semaine) |
| `POST /api/v1/plateforme/locataires/{id}/fournisseur-identite` | E1 | 500 ms | à mesurer (MT-12 a, fin de semaine) |
| `GET /api/v1/plateforme/offres` | L1 | 150 ms | à mesurer (MT-10 b, fin de semaine) |
| `POST /api/v1/plateforme/offres` · `POST /api/v1/plateforme/offres/{id}` | E1 | 500 ms | à mesurer (MT-10 b, fin de semaine) |
| `GET /api/v1/plateforme/modules` | L1 | 150 ms | à mesurer (MT-10 b, fin de semaine) |
| `GET /api/v1/plateforme/modules/{code}/locataires` | L2 | 300 ms | à mesurer (ST-65, fin de semaine) |
| `GET /api/v1/plateforme/synthese` | L2 | 300 ms | à mesurer (ST-65, fin de semaine) |
| `GET /api/v1/plateforme/locataires/{id}/abonnement` | L1 | 150 ms | à mesurer (MT-10 b, fin de semaine) |
| `POST /api/v1/plateforme/locataires/{id}/abonnement` | E1 | 500 ms | à mesurer (MT-10 b, fin de semaine) |
| `POST /api/v1/acces/utilisateurs` (plafond de licences contrôlé) | E1 | 500 ms | à mesurer (MT-10 b : deux lectures de plus) |
| `GET /api/v1/plateforme/taxes` · `GET /api/v1/plateforme/prefactures` | L1 | 150 ms | à mesurer (MT-10 c, fin de semaine) |
| `POST /api/v1/plateforme/taxes` · `POST /api/v1/plateforme/taxes/{id}` · `POST /api/v1/plateforme/offres/{id}/tarif` | E1 | 500 ms | à mesurer (MT-10 c) |
| `POST /api/v1/plateforme/prefactures/{id}/validation` | E1 | 500 ms | à mesurer (MT-10 c) |
| `POST /api/v1/plateforme/prefactures/calcul` | Traitement | 30 s pour 200 tenants | à mesurer (MT-10 c : une lecture d'accès, d'offre et de licences par tenant) |
| `GET /api/v1/plateforme/prefactures/export` | Export | 5 s | à mesurer (MT-10 c) |
| `GET /api/v1/plateforme/arrets` | L2 | 300 ms | à mesurer (ST-41, fin de semaine) |
| `POST /api/v1/plateforme/arrets` · `POST /api/v1/plateforme/arrets/{id}/retrait` | E1 | 500 ms | à mesurer (ST-41, fin de semaine) |
| `GET /api/v1/arrets-planifies` | L1 | 150 ms | à mesurer (ST-41 : lu par chaque écran d'une session de tenant, fin de semaine) |
| `GET /api/v1/soutien/billets` · `GET /api/v1/soutien/billets/{id}` · `GET /api/v1/plateforme/billets` · `GET /api/v1/plateforme/billets/synthese` · `GET /api/v1/plateforme/billets/{id}` | L2 | 300 ms | à mesurer (ST-68, fin de semaine) |
| `POST /api/v1/soutien/billets` (capture d'au plus 3 Mio comprise) | E1 | 800 ms | à mesurer (ST-68 : chiffrement AES-GCM de la capture, fin de semaine) |
| `GET /api/v1/soutien/billets/{id}/capture` · `GET /api/v1/plateforme/billets/{id}/capture` · `POST /api/v1/soutien/billets/{id}/messages` · `POST /api/v1/plateforme/billets/{id}/messages` · `POST /api/v1/plateforme/billets/{id}/priorite` · `POST /api/v1/plateforme/billets/{id}/statut` | E1 | 500 ms | à mesurer (ST-68, fin de semaine) |
| `GET /api/v1/integration/lots` | L1 | 150 ms | à mesurer (ST-10, fin de semaine) |
| `POST /api/v1/integration/connecteurs/{code}/lots` | Traitement | 5 000 messages en 10 min | à mesurer avec les volumes de Q-05 (ST-10, ADR 0023) |
| `GET /api/v1/integration/reprises` · `GET /api/v1/integration/reprises/{reprise}/rejets` | L2 | 300 ms | nominal (10 fils, 120 s, 6 déc. 2026) : 63 ms et 61 ms ✔ (ST-47, `perf/plans/st47.jmx`) — listes paginées |
| `GET /api/v1/integration/reprises/gabarit` | L1 | 150 ms | nominal (10 fils, 120 s, 6 déc. 2026) : 49 ms ✔ (ST-47, `perf/plans/st47.jmx` : fichier constant, aucune lecture en base) |
| `POST /api/v1/integration/reprises/portages` | Traitement | 5 000 lignes en 10 min | petits fichiers (3 lignes rejetées), 6 déc. 2026 : p95 144 ms, 0 % 5xx ; débit à mesurer avec les volumes de Q-104 (ST-47, ADR 0050 : un rapprochement et une écriture par ligne ; depuis ST-53 et ST-54, au plus une inscription du patient absent — chiffrement du nom et de l'identifiant, insertion — et une annotation d'origine par ligne reprise ; tir d'un fichier avec identité et origine à ajouter à `perf/plans/st47.jmx`, prochain tir de nuit) |
| `GET /api/v1/integration/reprises/precautions/gabarit` | L1 | 150 ms | nominal (10 fils, 120 s, 6 déc. 2026) : 80 ms ✔ (ST-48, `perf/plans/st48.jmx` : fichier constant, aucune lecture en base) |
| `POST /api/v1/integration/reprises/precautions` | Traitement | 5 000 lignes en 10 min | petits fichiers, 6 déc. 2026 : p95 437 ms, 0 % 5xx ; débit à mesurer avec les volumes de Q-104 (ST-48, ADR 0050 : un rapprochement, trois correspondances et une écriture par ligne ; depuis ST-53 et ST-54, au plus une inscription du patient absent et une insertion dans `precaution.origine_reprise` par ligne reprise ; tir avec identité et origine à ajouter à `perf/plans/st48.jmx`, prochain tir de nuit) |
| `GET /api/v1/integration/reprises/cas/gabarit` | L1 | 150 ms | nominal (10 fils, 120 s, 6 déc. 2026) : 92 ms ✔ (p99 152 ms) (ST-49, `perf/plans/st49.jmx` : fichier constant, aucune lecture en base) |
| `POST /api/v1/integration/reprises/cas` | Traitement | 5 000 lignes en 10 min | petits fichiers, 6 déc. 2026 : p95 506 ms, 0 % 5xx ; débit à mesurer avec les volumes de Q-104 (ST-49, ADR 0053 : un rapprochement, trois correspondances, un contrôle de doublon et une écriture par ligne, aucun événement publié) |
| `GET /api/v1/integration/reprises/eclosions/gabarit` | L1 | 150 ms | nominal (10 fils, 120 s, 6 déc. 2026) : 58 ms ✔ (ST-50, `perf/plans/st50.jmx` : fichier constant, aucune lecture en base) |
| `POST /api/v1/integration/reprises/eclosions` | Traitement | 5 000 lignes en 10 min | petits fichiers, 6 déc. 2026 : p95 237 ms, 0 % 5xx ; débit à mesurer avec les volumes de Q-104 (ST-50, ADR 0050 : un contrôle d'installations, jusqu'à trois traductions de codes, un contrôle de doublon et une écriture par ligne, sans patient ni événement publié) |
| `GET /api/v1/developpement/profils` | L1 | 150 ms | profil local seulement (MT-02 ter, ADR 0018) : hors engagement de service |
| `POST /api/v1/developpement/sessions` | E1 | 500 ms | profil local seulement (MT-02 ter, ADR 0018) : hors engagement de service |

### Mesures du 10 novembre 2026 (ST-13, jeu « volume » : 400 000 patients, 3 tenants)

- **Correctif trouvé par le tir** : la recherche de patients durait 22 s au p95. En plan générique (requête préparée), les filtres
  optionnels « `:x IS NULL OR …` » empêchaient tout usage d'index (16 s, `EXPLAIN ANALYZE`). Filtres assemblés selon les critères
  présents et préfixe en bornes `~>=~`/`~<~` servies par l'index `text_pattern_ops`, ordre fourni par l'index : 0,3 ms (page),
  5,5 ms (total).
- **Démasquage reclassé de L1 en E1** : l'opération écrit de façon synchrone au journal de consultation avant de répondre
  (EF-026) ; ce n'est pas une lecture. Mesuré à 265 ms au p95 à 1 utilisateur. Piste : une seule transaction pour la lecture,
  la vérification du type et la consignation (trois aujourd'hui).
- **Profil nominal (10 utilisateurs, 120 s) non concluant** : le poste de mesure était saturé (charge moyenne 370 à 450, dont
  l'indexation Java de l'IDE à 500 % de CPU) ; même la lecture triviale du référentiel dépassait 500 ms. Le verdict nominal
  doit être refait sur un poste ou un environnement dédié avant d'être présenté au client. Aucune erreur 5xx, aucune assertion
  en échec sur 6 000 requêtes.
- Rapports : `perf/rapports/` (verdict, tableau de bord JMeter, résultats bruts).

## 4. Projet de performance

Projet séparé [`perf/`](../../perf/README.md) (PERF-01) : plans JMeter par story, données CSV, `verifier-slo` qui lit ce document.

## SLI par tenant (ST-12 b)

Les requêtes HTTP sont mesurées par Micrometer (`http.server.requests`) avec l'étiquette `locataire` (identifiant du tenant, `plateforme`
pour la console, `aucun` avant authentification) et le gabarit de route (`uri`). Les seaux d'histogramme suivent les classes de SLO
(150 ms, 300 ms, 500 ms, 1 s, 2 s, 5 s). Le collecteur de l'exploitation lit `/actuator/prometheus` avec un jeton de plateforme muni de
`plateforme.sli.lire` ; toute autre demande est refusée.

| SLI | Requête PromQL (fenêtre de 5 min, par tenant) |
|---|---|
| Latence p95 | `histogram_quantile(0.95, sum by (le, locataire) (rate(http_server_requests_seconds_bucket{uri!~"/actuator.*"}[5m])))` |
| Part sous le SLO L2 (300 ms) | `sum by (locataire) (rate(http_server_requests_seconds_bucket{le="0.3"}[5m])) / sum by (locataire) (rate(http_server_requests_seconds_count[5m]))` |
| Disponibilité (hors 5xx) | `1 - sum by (locataire) (rate(http_server_requests_seconds_count{status=~"5.."}[5m])) / sum by (locataire) (rate(http_server_requests_seconds_count[5m]))` |
| Volume | `sum by (locataire) (rate(http_server_requests_seconds_count[5m]))` |

Un tenant est **dégradé** si sa disponibilité passe sous 99,9 % sur la plage 7 h – 19 h, ou si son p95 dépasse le SLO de la classe de
l'opération (tableau §3) ; l'alerte et le tableau de bord relèvent de l'exploitation (outil de supervision du fournisseur, ST-12).

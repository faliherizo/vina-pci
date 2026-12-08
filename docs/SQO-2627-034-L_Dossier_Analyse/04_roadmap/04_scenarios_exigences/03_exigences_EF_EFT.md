# Scénarios — exigences fonctionnelles EF et transverses multi-tenant EFT

> Exigences de travail dérivées du devis ([EF/EFT](../../02_exigences/01_exigences_fonctionnelles.md)). Chaque ligne renvoie au
> critère officiel correspondant (grille A/B) et au test qui la prouve. Légende : [README](README.md).
> Refus et cas limites (26 novembre 2026) : cinq spécifications `…-refus` (validation par champ, 403, 404 depuis l'organisation
> voisine, limites de date, de période et de pagination) ; cas d'essai détaillés par exigence dans la
> [matrice E2E](../03_scenarios_e2e_exigences.md).

## Exigences fonctionnelles EF

| Exigence | Critères | Scénario | Vérification | Statut |
|---|---|---|---|---|
| EF-001 Surveillance prospective en temps réel | A.1.1, A.5.1 | Définition publiée · résultat conforme reçu · cas candidat aussitôt, jamais confirmé sans décision. | BDD `01-surveillance` ; E2E `st03-surveillance`, `st02-cas` ; refus et limites : `ef001-surveillance-refus` | ✅ |
| EF-002 Programmes DACD, SARM, ERV, EPC, bactériémies, influenza, gastro, syndromique | A.1.2.x, A.1.6 | Plan de scénario sur chaque programme du jeu · résultat · cas candidat du programme. | BDD `01-surveillance` ; E2E `ef002-programmes` ; refus et limites : `ef001-surveillance-refus` | ✅ |
| EF-003 Procédures de soins (PAV, cathéter, sonde, ISO) | A.1.2.2, A.1.2.3, A.1.3, A.1.4 | Exposition déclarée puis retirée · jours-exposition au dénominateur. | E2E `ef003-procedures`, `st03bis-expositions` ; refus et limites : `ef004-parcours-refus` | ✅ |
| EF-004 Isolements et transferts en temps réel | A.1.7, A.7.1 | ADT admission, transfert, sortie · mouvements du séjour ; précaution déclarée puis levée. | BDD `04-parcours-patients` ; E2E `st04-parcours` ; refus et limites : `ef004-parcours-refus` | ✅ |
| EF-005 Gestion des éclosions (courte et longue durée) | A.1.1 | Signal de regroupement · éclosion ouverte, cas rattachés, clôture contrôlée. | BDD `05-eclosions` ; E2E `st06-eclosions` ; refus et limites : `ef001-surveillance-refus` | ✅ |
| EF-006 Porteurs suivis sur tout le parcours, alerte porteur | A.4.2, A.2.1 | Portage déclaré · réadmission · une alerte porteur, accusée. | BDD `03-porteurs-alertes` ; E2E `st05-portages` ; refus et limites : `ef004-parcours-refus` | ✅ |
| EF-007 Répartition par installation, secteur, unité | A.4.5, B.1.2 | Taux et statistiques ventilés par installation et par unité. | BDD `02-indicateurs` ; E2E `st08-indicateurs`, `a15-ventilation-specialite` ; refus et limites : `ef012-referentiels-refus` | ✅ |
| EF-008 Rapports à jour (courbes, lignes du temps, taux) | A.1.7.2, A.7.3 | Courbe hebdomadaire ; taux recalculé à la révision de l'indicateur. | BDD `02-indicateurs` ; E2E `st08-indicateurs` ; refus et limites : `ef008-rapports-refus` | ✅ |
| EF-009 Extraction Word, Excel, PowerPoint | A.1.7.1, B.1.8, B.2.4 | Export de chaque format · type de fichier et signature attendus. | BDD `02-indicateurs` « Exports par format » ; E2E `ef009-formats` ; refus et limites : `ef008-rapports-refus` | ✅ |
| EF-010 Interopérabilité SI-SPIN | A.3.2, A.3.3, B.7.3 | Cas décidé · transmission préparée sans saisie. | BDD `06-interoperabilite` ; E2E `st07a-transmissions` | ✅ sur simulateur (ST-44) ; format officiel Q-07 |
| EF-011 Interaction ESV2 | B.7.2, B.7.16 | Réception MLLP depuis l'engin d'interface. | INT ; E2E `st15-mllp` | ✅ MLLP (ST-15) ; topologie Q-51 |
| EF-012 Systèmes sources (Clinibase, SICHELD, SIL-P…) | A.6.1, B.7.5, B.7.14 | ADT et ORU par connecteur · intégrés au bon patient ; exception sinon. | BDD `06-interoperabilite` ; E2E `ef012-sources`, `st01-adt`, `st01bis-oru` ; refus et limites : `ef012-referentiels-refus` | ✅ par connecteur (hypothèse Q-04) |
| EF-013 Chargement initial de l'outil maison | B.6.10, B.7.7 | Lot rejoué (HL7, ou CSV décrit, ST-29) · rapport de réconciliation (traités, doublons, rejetés). | BDD `06-interoperabilite` « Lot de migration » ; E2E `st10-migration`, `st47`–`st50` (reprises) | ✅ système maison repris par gabarit ou description (ST-47 à ST-54) ; colonnes Q-85 |
| EF-014 Création, modification, validation selon les droits | B.8.2 | Chaque profil essaie chaque opération · accordée ou refusée (403). | BDD `07-droits-securite` « Droits par profil » ; E2E `ef014-droits` ; refus et limites : `ef023, ef004, ef001, ef008, ef012-referentiels-refus (403)` | ✅ |
| EF-015 Interface conviviale | B.1.1, B.1.4 | Chaque écran : axe-core à 0, 4 largeurs, cibles ≥ 44 px. | E2E `ecrans` ; refus et limites : `états d'erreur de ef023, ef001, ef008-…-refus` | ✅ |
| EF-016 Pratiques uniformisées | B.7.6 | Catalogue, valeurs en vigueur, correspondances de codes source. | BDD `08-configuration-multitenant` « Correspondances » ; E2E `mt04-catalogues` ; refus et limites : `ef012-referentiels-refus` | ✅ |
| EF-017 Consultation régionale autorisée | A.4.5 | Utilisateur régional voit les deux installations ; utilisateur limité à une installation ne voit que la sienne. | BDD `07-droits-securite` « Une conseillère limitée à une installation… » ; E2E `ef017-portee-installation` (rôle attribué pour une installation, fiche du patient) ; refus et limites : `ef023, ef004, ef001-…-refus (404 depuis l'organisation voisine)` | ✅ |
| EF-018 Historique et traçabilité | B.9.1, B.9.2 | Journal de configuration, versions de cas, transfert annulé gardé, journal des consultations. | BDD `07-droits-securite` ; E2E `mt05-journal`, `mt09c-preuves` ; refus et limites : `ef023-patient-refus, ef008-rapports-refus` | ✅ |
| EF-019 Règles configurables et évolutives | A.5.2, A.6.2 | Définition révisée et publiée · effective sans redéploiement. | BDD `01-surveillance` « Révision d'une définition » ; E2E `st03-surveillance`, `a51-surveillance-programmes` ; refus et limites : `ef001-surveillance-refus` | ✅ |
| EF-020 Recherche patient et chronologie régionale | A.7.1 | Recherche par nom et date de naissance ; séjours de deux installations dans la même fiche. | BDD `04-parcours-patients` « Recherche » ; E2E `ef020-recherche` ; refus et limites : `ef023-patient-refus` | ✅ |
| EF-021 Cas liés et constitution d'une éclosion | A.1.1 | Cas rattachés à l'éclosion avec justification. | BDD `05-eclosions` ; refus et limites : `ef001-surveillance-refus` | ✅ |
| EF-022 Vues par rôle | B.1.11 | Tableau de bord et menus selon les permissions du rôle. | BDD `08-configuration-multitenant` « Tableau de bord par rôle » ; E2E `mt06-tableau-de-bord` | ✅ |
| EF-023 Fiche patient et champs configurables | — | Fiche créée (nom, prénom, naissance, identifiants) ; sexe administratif configurable. | BDD `04-parcours-patients` « Fiche patient » ; E2E `st13-identifiants`, `st13bis-sexe` ; refus et limites : `ef023-patient-refus` | ✅ |
| EF-024 Identifiants typés configurables | — | Types créés par la pilote (portée, sensibilité, masquage). | BDD `04-parcours-patients` « Types d'identifiant » ; refus et limites : `ef023-patient-refus` | ✅ |
| EF-025 Recherche par valeur exacte d'identifiant (empreinte) | — | Recherche par NAM exact dans l'écran (type et valeur, valeur jamais dans l'URL) · trouvé ; valeur voisine · personne ; saisie incomplète expliquée. | BDD `04-parcours-patients` « Recherche par identifiant » ; E2E `ef025-recherche-identifiant` (écran livré le 22 novembre 2026) ; refus et limites : `ef023-patient-refus` | ✅ |
| EF-026 Masquage et démasquage motivé, consigné | B.9.1 | Identifiant masqué ; démasquage avec motif · valeur rendue et consultation consignée. | BDD `04-parcours-patients` « Démasquage motivé » ; refus et limites : `ef023-patient-refus` | ✅ (écart D-01 corrigé le 26 novembre 2026) |
| EF-027 Type à sensibilité élevée inactif par défaut | B.14.1 | Activation du NAS sans justification refusée sur le champ. | BDD `04-parcours-patients` « Sensibilité élevée » ; E2E `ef027-sensibilite` ; refus et limites : `ef023-patient-refus` | ✅ |

## Exigences transverses multi-tenant EFT

| Exigence | Scénario | Vérification | Statut |
|---|---|---|---|
| EFT-001 Isolation des données par tenant | Une donnée créée dans un tenant est introuvable (404) depuis un autre tenant. | BDD `08-configuration-multitenant` « Isolation » ; INT (RLS forcée) ; refus et limites : `E2E ef023, ef004, ef001, ef012-…-refus (404 depuis l'organisation voisine)` | ✅ |
| EFT-002 Tenant résolu côté serveur | Tenant non inscrit ou suspendu refusé (401) ; un en-tête de tenant est ignoré. | BDD `08-configuration-multitenant` « Tenant résolu côté serveur » ; E2E `mt01-locataires` | ✅ |
| EFT-003 Console d'administration du tenant | Catalogues, règles, rôles, formulaires, notifications, rétention paramétrés par la pilote. | BDD `07-droits-securite` (rôles, révocation, conservation), `08-configuration-multitenant` (correspondances, tableau de bord, aide) | ✅ |
| EFT-004 Configuration versionnée, auditée, approuvée | Définition publiée par une autre personne que son auteur ; version au journal. | BDD `01-surveillance` « Publication par une autre personne » | ✅ |
| EFT-005 Appliquée sans redéploiement | Définition publiée · effective au résultat suivant. | BDD `01-surveillance` | ✅ |
| EFT-006 Un utilisateur dans plusieurs tenants | Le même sujet a un rôle dans deux tenants · chaque jeton ne voit que son tenant. | BDD `08-configuration-multitenant` « Un utilisateur de deux tenants… » ; E2E `eft006-multi-tenant` | ✅ |
| EFT-007 Traitements asynchrones dans le contexte du tenant | Message en exception · notification préparée dans le tenant du message. | BDD `06-interoperabilite` « Exceptions » ; E2E `mt08-notifications` | ✅ |
| EFT-008 Console opérateur séparée | L'opératrice inscrit et suspend un tenant ; aucun accès clinique avec son jeton. | BDD `08-configuration-multitenant` « Console opérateur » ; E2E `mt01bis-console` | ✅ |

# Cas de tests des exigences fonctionnelles (annexe 7.00, section A)

> Fiche générée depuis [`e2e/donnees/cas-de-tests-a.json`](../donnees/cas-de-tests-a.json) par `npm run cas-de-tests` : ne pas la modifier à la main. `a00-exigences-fonctionnelles` vérifie qu'elle est à jour et que chaque test cité existe.

51 critères, 90 cas de tests, chacun prouvé par un test Playwright dont les données viennent d'un JSON de `e2e/donnees/`, validé au chargement par `e2e/src/donnees.ts`.

| Critère | Exigence | Obligatoire | Fonctionnalités | Cas |
|---|---|---|---|---|
| [A.1.1](A.1.1.md) | Surveillance en temps réel des BMR et autres pathogènes, alerte visuelle ; analyses rétrospectives et prospectives | Oui | 5 | 9 |
| [A.1.2](A.1.2.md) | Surveillance de l'intégralité des processus SI-SPIN | Oui | 3 | 15 |
| [A.1.2.1](A.1.2.1.md) | Bactériémies nosocomiales pan-hospitalières, alerte visuelle | Oui | 2 | 2 |
| [A.1.2.2](A.1.2.2.md) | Bactériémies sur cathéter central aux soins intensifs | Oui | 2 | 1 |
| [A.1.2.3](A.1.2.3.md) | Bactériémies sur accès veineux en hémodialyse | Oui | 2 | 2 |
| [A.1.2.4](A.1.2.4.md) | SARM (infection et colonisation) | Oui | 2 | 2 |
| [A.1.2.5](A.1.2.5.md) | ERV (infection et colonisation) | Oui | 2 | 2 |
| [A.1.2.6](A.1.2.6.md) | BGNPC (infection et colonisation) | Oui | 2 | 2 |
| [A.1.2.7](A.1.2.7.md) | Complications DACD (décès, colectomies) | Oui | 3 | 5 |
| [A.1.2.8](A.1.2.8.md) | Résultats COVID-19 reçus en texte | Oui | 1 | 1 |
| [A.1.2.9](A.1.2.9.md) | BGNMR (infection et colonisation) | Oui | 1 | 1 |
| [A.1.3](A.1.3.md) | Infections de sites opératoires (souhaitable) | Souhaitable | 2 | 3 |
| [A.1.4](A.1.4.md) | Infections urinaires associées | Oui | 2 | 2 |
| [A.1.5](A.1.5.md) | Taux d'incidence en temps réel par unité, médecin, groupe de patients | Oui | 2 | 4 |
| [A.1.6](A.1.6.md) | Pathogènes émergents, BGN résistants, ESKAPE, influenza, gastro, COVID-19, complications | Oui | 2 | 5 |
| [A.1.7](A.1.7.md) | Isolements en établissement en temps réel ; exemples de tableaux | Oui | 2 | 2 |
| [A.1.7.1](A.1.7.1.md) | Rapports exportables : nombres absolus et taux par unité, service, médecin, chirurgie, groupe | Oui | 3 | 8 |
| [A.1.7.2](A.1.7.2.md) | Courbes épidémiologiques, graphiques et tableaux exportables (BMR, PAV, bactériémies) | Oui | 3 | 4 |
| [A.1.7.3](A.1.7.3.md) | Numérateurs et dénominateurs par service, unité, procédure, chirurgie, chirurgien | Oui | 4 | 9 |
| [A.1.8](A.1.8.md) | Taux par 1 000 / 10 000 jours-présence, par service, médecin, unité, établissement, période financière, année | Oui | 2 | 4 |
| [A.2.1](A.2.1.md) | Facteurs de risque (contacts, temps d'exposition, croisement) ; alertes personnalisables au retour d'un cas contact | Oui | 2 | 2 |
| [A.3.1](A.3.1.md) | Normes et nomenclature SPIN | Oui | 1 | 1 |
| [A.3.2](A.3.2.md) | Classifier selon SPIN et transmettre automatiquement | Oui | 2 | 2 |
| [A.3.3](A.3.3.md) | Interface fonctionnelle SPIN testée avec succès | Oui | 2 | 2 |
| [A.3.4](A.3.4.md) | Cadre de référence des infections nosocomiales | Oui | 1 | 1 |
| [A.3.5](A.3.5.md) | Intégrer les mises à jour INSPQ avant leur entrée en vigueur | Oui | 2 | 2 |
| [A.4.1](A.4.1.md) | Comptabiliser les patients colonisés ou infectés par un organisme résistant | Oui | 1 | 1 |
| [A.4.2](A.4.2.md) | Marquage « tag » manuel ou automatique des porteurs | Oui | 2 | 2 |
| [A.4.3](A.4.3.md) | Synchronisation bidirectionnelle avec l'admission (souhaitable) | Souhaitable | 3 | 3 |
| [A.4.4](A.4.4.md) | Nombre total et taux des organismes multirésistants | Oui | 1 | 1 |
| [A.4.5](A.4.5.md) | Interroger toutes les installations, filtrer par infection, installation, unité, service, médecin | Oui | 2 | 3 |
| [A.4.6](A.4.6.md) | Mortalité liée aux infections (souhaitable) | Souhaitable | 1 | 2 |
| [A.4.7](A.4.7.md) | Taux d'infections de sites chirurgicaux par site, par pathogène | Oui | 3 | 3 |
| [A.4.8](A.4.8.md) | Rapport de mortalité (souhaitable) | Souhaitable | 1 | 1 |
| [A.4.9](A.4.9.md) | Taux d'infections dus aux organismes résistants et multirésistants | Oui | 1 | 1 |
| [A.4.10](A.4.10.md) | Rapport de durée d'hospitalisation (souhaitable) | Souhaitable | 3 | 6 |
| [A.4.11](A.4.11.md) | Taux de réadmission < 30 jours (souhaitable) | Souhaitable | 3 | 3 |
| [A.4.12](A.4.12.md) | Complications (colectomies, mortalité post-DACD) avec alertes (souhaitable) | Souhaitable | 2 | 3 |
| [A.4.13](A.4.13.md) | Indicateurs personnalisables (conformité, incidence) (souhaitable) | Souhaitable | 2 | 2 |
| [A.5.1](A.5.1.md) | Surveillance automatisée selon algorithmes INSPQ | Oui | 3 | 7 |
| [A.5.2](A.5.2.md) | Adapter les règles aux normes de l'organisme | Oui | 1 | 1 |
| [A.5.3](A.5.3.md) | Exemples concrets de règles | Oui | 1 | 1 |
| [A.6.1](A.6.1.md) | Compiler et intégrer diverses bases, surveillance quantitative et qualitative | Oui | 3 | 5 |
| [A.6.2](A.6.2.md) | Ajouter de nouvelles règles à tout moment | Oui | 2 | 2 |
| [A.7.1](A.7.1.md) | Localiser les patients opérés, suivre leur parcours (lieu, durée, service, médecin) avec alerte | Oui | 3 | 6 |
| [A.7.2](A.7.2.md) | Trier selon sexe, âge, spécialité, raison d'admission, durée | Oui | 3 | 6 |
| [A.7.3](A.7.3.md) | Courbes de tendances, taux d'incidence/prévalence | Oui | 3 | 3 |
| [A.7.4](A.7.4.md) | Comparer des courbes de tendances | Oui | 2 | 6 |
| [A.7.5](A.7.5.md) | Croiser les domaines pour détecter des corrélations (souhaitable) | Souhaitable | 2 | 3 |
| [A.7.6](A.7.6.md) | Historique des alertes consultable | Oui | 1 | 1 |
| [A.7.7](A.7.7.md) | Créer de nouvelles alertes selon les besoins | Oui | 1 | 1 |

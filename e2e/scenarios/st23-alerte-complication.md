# ST-23 — Alerte sur complication (A.4.12, A.1.2.7)

Récit : [ST-23](../../docs/SQO-2627-034-L_Dossier_Analyse/05_stories/ST-23/01_story_et_analyse.md) · ADR 0035 · Données :
[`st23-alerte-complication.json`](../donnees/st23-alerte-complication.json) · Spécification :
[`st23-alerte-complication.spec.ts`](../tests/st23-alerte-complication.spec.ts).

| # | Scénario | Étant donné | Quand | Alors |
|---|---|---|---|---|
| 1 | Désignation et alerte (CA-1, CA-4) | un formulaire publié propre au tir et un destinataire unique | l'administratrice coche le formulaire et enregistre, puis une complication est saisie | la case reste cochée après rechargement, la boîte d'envoi contient une notification « Complication saisie » pour ce destinataire ; axe-core à 0 |
| 2 | Formulaire non désigné (CA-2) | un formulaire publié, non désigné, et un destinataire unique | un événement est saisi | aucune notification pour ce destinataire |

La désignation et les destinataires valent pour tout le tenant : les scénarios s'exécutent en série, à la seule largeur 1280, remplacent la désignation (au plus 20)
et identifient leur alerte par une adresse unique. Le refus d'un formulaire inconnu (CA-3) et de la permission (CA-5) sont
prouvés par `AlertesComplicationControllerTest`.

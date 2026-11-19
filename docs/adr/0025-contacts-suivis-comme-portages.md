# ADR 0025 — Contacts suivis comme portages ; acquisition du cas calculée à sa création

- **Statut :** Accepté · **Date :** 2026-11-19

## Contexte
A.2.1 et le critère 3 (éliminatoire) exigent de recenser les contacts d'un cas, d'alerter au retour d'un contact et de distinguer les
infections nosocomiales des communautaires. Le module `alerte` (ST-05) émet déjà une alerte à chaque mouvement d'un patient porteur ;
le parcours connaît les présences par unité ; l'évaluation des définitions connaît le séjour du résultat.

## Options
1. Nouveau module « contacts » avec son propre registre et ses propres alertes : duplique ST-05 (alertes, accusé, notifications).
2. **Contact suivi = portage** dont l'agent est une valeur du catalogue désigné (ex. « Contact SARM ») ; recherche des contacts par un
   port de lecture publié par `parcours`.
3. Acquisition calculée à l'affichage : filtre serveur impossible (donnée d'un autre module), pagination faussée.

## Décision
Option 2 pour les contacts ; pour l'acquisition, **calcul à la création du cas**, stocké sur le cas, à partir du seuil du tenant
(paramètres de surveillance) et de l'admission du séjour (évaluation : séjour du résultat ; déclaration : séjour lu par le port du
parcours). Un cas existant ou sans seuil est « indéterminé ». La correction du début d'un cas ne recalcule pas l'acquisition
(limite connue, à reprendre si le besoin l'exige).

## Conséquences
- (+) Alertes au retour, accusé, notifications et levée du suivi sans code nouveau ; libellés d'alerte personnalisables par le tenant.
- (+) Registre filtrable côté serveur par acquisition.
- (−) Le catalogue des agents mêle porteurs et contacts : le tenant nomme ses valeurs en conséquence (« Contact … »).
- (−) Changer le seuil n'affecte que les cas créés ensuite.

# A.7.7 — Une nouvelle alerte créée selon les besoins

**Exigences.** A.7.7 (créer de nouvelles alertes selon les besoins), A.4.2 (marquage porteur) ; EF-006.
**Spécification** `e2e/tests/a77-nouvel-agent.spec.ts` · **données** `e2e/donnees/a77-nouvel-agent.json`.

```gherkin
# language: fr
Fonctionnalité: Nouvel agent d'alerte ajouté par le tenant

  Contexte:
    Étant donné le catalogue des agents (BMR) désigné dans les paramètres des alertes
    Et un nouvel agent ajouté à ce catalogue dans l'écran des catalogues, sans redéploiement

  Scénario: Le nouvel agent déclenche ses propres alertes
    Étant donné un patient fictif admis, déclaré porteur du nouvel agent dans sa fiche
    Lorsque le système d'admission transfère le patient dans une autre unité
    Alors la file des alertes présente une alerte de ce nouvel agent pour le patient
    Et l'écran ne présente aucune violation d'accessibilité
```

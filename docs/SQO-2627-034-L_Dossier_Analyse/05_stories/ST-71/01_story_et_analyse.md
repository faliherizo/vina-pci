# ST-71 — Visites à l'urgence reçues en `ADT^A04` (Medurge par eClinibase)

| Épopée | Modules | Exigences |
|---|---|---|
| Interfaces, alerte | `integration` (traitement ADT), `parcours` (séjour), `alerte` (alerte à l'arrivée, inchangée) | Réponse **E-113** (addenda 05) ; EF-006, EF-020, A.2.1 ; B.7 |

## Récit
En tant que conseillère en prévention des infections, je veux qu'un usager inscrit à l'urgence soit connu de la plateforme dès son
inscription, afin d'être alertée si c'est un porteur connu et de retrouver sa présence à l'urgence dans les expositions.

## Validation au regard du besoin
- **E-113** : les visites à l'urgence (Medurge) parviennent dans le flux ADT d'**eClinibase**, en `ADT^A04` (inscription d'un patient
  externe ou d'urgence, HL7 v2.5 § 3.3.4).
- Aujourd'hui, `A04` part en exception (`EvenementNonPrisEnCharge`) : un porteur de BMR qui se présente à l'urgence ne déclenche
  **aucune alerte** avant son hospitalisation (`A01` ou `A06`), alors que l'urgence est un lieu de transmission (EF-006 « pendant tout
  leur parcours »).
- `A06` (patient externe devenu hospitalisé) et `A07` (l'inverse) changent la classe du patient sans nouvelle visite : ce sont des
  **passages** vers l'unité portée par `PV1-3`, comme un transfert `A02`.

## Critères d'acceptation
| ID | Critère | Test |
|---|---|---|
| CA-1 | Un `A04` reçu par un connecteur actif ouvre un séjour du patient rapproché, dans l'unité de `PV1-3` (l'urgence de l'installation), au moment `PV1-44` (à défaut `EVN-2`) ; il est « traité ». | `RecevoirVisiteUrgenceTest`, `TraitementAdtGestionnaireTest` |
| CA-2 | Le séjour ouvert par `A04` publie le même mouvement qu'une admission : l'alerte « porteur à l'arrivée » est levée pour un porteur connu. | `RecevoirVisiteUrgenceTest` |
| CA-3 | `A06` et `A07` déplacent le séjour de même numéro de visite vers l'unité de `PV1-3`, comme `A02`. | `TraitementAdtGestionnaireTest` |
| CA-4 | Une unité inconnue de l'installation met le message en exception `integration.unite-inconnue`, comme pour `A01`. | `TraitementAdtGestionnaireTest` |
| CA-5 | L'analyseur HL7 lit le moment de `A04` en `PV1-44`. | `AnalyseurHl7Test` |

## Conception
- `TraitementAdtGestionnaire` : `A04` emprunte le chemin de `A01` (même `AdmissionVue`, même rapprochement, contexte clinique et
  décès) ; `A06` et `A07` empruntent celui de `A02`. Aucun nouveau port, aucune nouvelle table : le séjour d'urgence est un séjour dans
  une unité de type urgence, déclarée par le tenant dans son organisation (ADR 0005).
- `AnalyseurHl7.moment` : `A04` lit `PV1-44` comme `A01`.
- Simulateur des sources (ST-44) : scénario `A04` ajouté pour la démonstration.

## Sécurité
Aucune route nouvelle ; idempotence `MSH-10` et isolation du tenant inchangées ; aucun renseignement dans les journaux.

## Statut
À réaliser.

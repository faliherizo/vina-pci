# MT-02 bis — Journalisation corrélée

| Épopée | Modules | Exigences |
|---|---|---|
| Multi-tenant (exploitation) | `commun` (journal applicatif), `notification`, `retention` (tâches planifiées), client (`app`) | ENF-028 (préservation de la preuve), normes §3.4, ST-12 (SLI par tenant) |

## Récit
En tant qu'exploitante de la plateforme, je veux que chaque ligne du journal applicatif porte la requête, le tenant et l'opération
qui l'ont produite, sans aucun renseignement personnel, afin d'enquêter sur un incident (ENF-028) et de mesurer chaque tenant (ST-12).

## Constat (12 novembre 2026)
Les normes §3.4 décrivent `ContexteJournal`, l'intercepteur des commandes, `JournalCapture`, `FrontiereErreur` : **aucun n'existe**.
Seul `CorrelationFiltre` pose `X-Request-Id` ; le MDC n'est jamais renseigné ; les tâches planifiées (MT-08) s'arrêtent au premier
tenant en erreur ; le client n'a pas de frontière d'erreur.

## Règles vérifiables
1. **Contexte** : le MDC n'est manipulé que par `ContexteJournal`, en portées `try-with-resources` qui rétablissent l'état ;
   clés `correlation`, `locataire`, `utilisateur` (sujet technique), `operation`.
2. **Requête HTTP** : `correlation` dès le premier filtre ; `locataire` et `utilisateur` une fois le jeton authentifié ; tout est retiré
   en fin de requête.
3. **Commandes** : aucune ligne dans les gestionnaires ; un intercepteur écrit INFO « commande traitée » (opération, durée) ou
   « commande refusée » (opération, code métier) ; une exception imprévue n'est pas journalisée là (une seule fois, par
   `TraitementErreursController`).
4. **Tâches planifiées** : `operation` = « module.tache », `locataire` posé par tenant servi ; une erreur d'accès aux données est un
   WARN, une autre erreur un ERROR avec pile, **et le tenant suivant est servi**.
5. **Sortie** : JSON structuré (ECS) hors profil local, avec les clés du MDC ; texte lisible en local.
6. **Règles exécutables** (ArchUnit `JournalisationTest`) : pas de `System.out/err`, `printStackTrace`, `java.util.logging` ; le domaine
   et l'api ne journalisent pas (sauf `TraitementErreursController`) ; `org.slf4j.MDC` réservé à `ContexteJournal`.
7. **Client** : frontière d'erreur de rendu sur la route racine (`errorElement`) affichant une page générique avec retour à l'accueil.

## Critères d'acceptation
| ID | Critère |
|---|---|
| CA-1 | **Étant donné** une commande réussie d'un tenant, **alors** une ligne INFO porte la corrélation de la requête, le tenant, l'opération et la durée. |
| CA-2 | **Étant donné** une commande refusée (règle métier), **alors** une ligne INFO « refusée » porte le code ; aucune ligne ERROR. |
| CA-3 | **Étant donné** une tâche planifiée dont un tenant échoue, **alors** les autres tenants sont servis et l'échec est journalisé avec son tenant. |
| CA-4 | **Étant donné** une requête terminée, **alors** le MDC du fil est vide. |
| CA-5 | **Étant donné** une erreur de rendu côté client, **alors** une page d'erreur accessible s'affiche au lieu d'un écran blanc. |

## Plan de tests
| Critère | Unitaire | Intégration | E2E |
|---|---|---|---|
| CA-1, CA-2, CA-4 | `ContexteJournalTest`, `JournalisationCommandesTest` (`JournalCapture`) | `JournalisationWebTest` | — |
| CA-3 | `ExpeditionPlanifieeTest`, `PurgePlanifieeTest` | — | — |
| CA-5 | `PageErreurInattendue.test.tsx` | — | `ecrans.spec.ts` (inchangé) |
| Règle 6 | `JournalisationTest` (ArchUnit) | — | — |

## Bilan (12 novembre 2026)
- Livré : `ContexteJournal` (portées), `CorrelationFiltre` (corrélation), `ContexteJournalFiltre` (tenant, sujet, après
  authentification), `JournalisationCommandesIntercepteur` (« traitée » / « refusée »), tâches planifiées isolées par tenant
  (WARN accès aux données, ERROR avec pile), sortie ECS (`PCI_JOURNAL_FORMAT`, texte en local et en test), ArchUnit
  `JournalisationTest`, `PageErreurInattendue` en `errorElement` de la route racine.
- Piège évité : les ressources d'un `try` se ferment avant ses `catch` ; la journalisation d'erreur est faite dans une méthode appelée
  sous la portée, sinon le tenant ou l'opération manquerait à la ligne.
- Portes : backend `verify` vert (2 090 tests) ; frontend `verifier` vert (563 tests, 100 % des lignes) ; E2E `ecrans` et
  `mt08-notifications` : 111 réussis, 1 échec à 768 px (« Paramètres des précautions ») non reproduit en relance isolée,
  instabilité sous charge parallèle à surveiller lors de la suite complète de fin de semaine.
- Non vérifié : la sortie JSON ECS à l'exécution (local, test, E2E et tir de performance tournent en texte).

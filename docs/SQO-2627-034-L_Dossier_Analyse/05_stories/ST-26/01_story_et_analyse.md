# ST-26 — Surveillance préventive des anomalies (règles d'alerte d'exploitation)

| Épopée | Modules | Exigences |
|---|---|---|
| Exploitation | documentation d'exploitation, test d'architecture (`exploitation`) | B.12.4, ENF-014 |

## Récit
En tant qu'exploitant de la plateforme, je veux des règles d'alerte prêtes à charger, afin d'être prévenu d'une dégradation
(erreurs, lenteur, saturation, interfaces muettes) avant que les utilisateurs la signalent.

## Hypothèses (à confirmer : Q-17)
| ID | Hypothèse |
|---|---|
| H-1 | L'organisme exploite Prometheus et Alertmanager, ou un outil qui lit le même format de règles. |
| H-2 | Seuils de départ : 1 % de 5xx, p95 de 2 s (ENF-031), tas à 90 %, disque à 10 %, 5 messages HL7 refusés en 15 minutes. |

## Règles vérifiables
1. Chaque règle porte une gravité (`critique`, `majeure`, `mineure`), un résumé et une action.
2. Chaque métrique citée est exposée par l'API, ou figure dans la liste justifiée des métriques créées à la première occurrence.

## Critères d'acceptation
| ID | Critère |
|---|---|
| CA-1 | **Étant donné** le fichier de règles, **lorsque** la construction s'exécute, **alors** une règle incomplète ou qui cite une métrique absente fait échouer le test. |
| CA-2 | **Étant donné** le guide d'exploitation, **alors** chaque alerte a sa première action. |

## Livré
`docs/exploitation/alertes-prometheus.yml`, `docs/exploitation/surveillance-preventive.md`, `AlertesPrometheusTest` (3 tests).
Constat en cours de route : écart E-19 (refus de paramètres hors RFC 9457, compté 5xx), consigné et suivi par un essai de pénétration, puis corrigé le même jour (branche `fix/e19-erreurs-conteneur`).

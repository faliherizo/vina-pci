# ST-25 — Fin de session après une inactivité paramétrable par le tenant

| Épopée | Modules | Exigences |
|---|---|---|
| Sécurité et accès | `identite` (paramètres de session), client (`identite`) | B.8.3 ; ADR 0026, ADR 0036 |

## Récit
En tant qu'administrateur des accès de l'organisation, je veux fixer le délai d'inactivité au-delà duquel une session se ferme, afin
d'appliquer la politique de sécurité de l'organisme quel que soit le mode de connexion.

## Validation au regard du besoin
- **B.8.3** : « fin de session après inactivité paramétrable ». Jusqu'ici, le délai venait du seul fournisseur d'identité (royaume
  Keycloak, ST-14) : une session de démonstration ou un fournisseur qui n'en annonce pas (Entra ID : renouvellement de 24 h, MT-12 a)
  n'avait aucune limite d'inactivité. Critère ◐.

## Hypothèses (à confirmer avec Q-17, politique de sécurité de l'organisme)
| ID | Hypothèse |
|---|---|
| H-1 | Délai par défaut **30 minutes** ; bornes 5 minutes à 8 heures. |
| H-2 | Le délai applicable est le **plus court** de celui du tenant et de celui du fournisseur d'identité. |
| H-3 | Le contrôle est fait par le **client** (l'API est sans état) : à l'échéance, la session de l'onglet se ferme et le jeton de renouvellement est oublié ; le jeton d'accès reste valide jusqu'à son expiration (≤ 1 h chez Entra ID, 8 h en démonstration). |
| H-4 | La console de l'éditeur n'a pas de tenant : son délai reste celui de son fournisseur. |

## Règles vérifiables
1. `GET|POST /api/v1/acces/session` (`identite.lire`, `identite.administrer`) ; `inactiviteMinutes` de 5 à 480, sinon 400 sur ce champ.
2. `GET /api/v1/connexion/session` : toute session d'un tenant lit le délai (30 si aucun réglage) ; une session de la console : 403.
3. Modification journalisée (ADR 0013, `identite.session.definir`).

## Critères d'acceptation
| ID | Critère |
|---|---|
| CA-1 | **Étant donné** un délai de 45 minutes défini par l'administrateur, **alors** toute session du tenant le lit ; un autre tenant lit 30. |
| CA-2 | **Étant donné** un délai de 1 minute, **lorsqu'**aucune activité n'a lieu pendant ce délai, **alors** la session se ferme, même ouverte en démonstration. |
| CA-3 | **Étant donné** un délai hors bornes, **alors** l'enregistrement est refusé et l'écran dit quoi corriger (axe-core à 0). |
| CA-4 | **Étant donné** un utilisateur sans `identite.administrer`, **alors** la définition est refusée (403). |

## Conception
Agrégat `ParametresSession` (table `identite.parametres_session`, une ligne par tenant, RLS forcée), gestionnaires de lecture et de
définition, `ParametresSessionController` ; client : `useDelaiInactiviteTenant`, `delaiApplicable`, section « Fin de session » de
l'écran Accès et rôles (UI-77).

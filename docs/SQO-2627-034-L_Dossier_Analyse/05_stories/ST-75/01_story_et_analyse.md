# ST-75 — Journaux consultables par le pilote et le détenteur de l'information

| Épopée | Modules | Exigences |
|---|---|---|
| Sécurité, preuve | `identite` (rôles de démonstration), `audit` (permissions existantes) | Réponse **E-144** (addenda 05) ; B.9.1, B.10.11 ; Loi 5 |

## Récit
En tant que détenteur de l'information de la direction PCI, je veux consulter le journal d'audit et le journal des consultations,
afin de répondre de l'usage des renseignements de santé dont j'ai la garde, sans accéder aux dossiers eux-mêmes.

## Validation au regard du besoin
- **E-144** : le journal d'audit et le journal des consultations sont consultables par le **pilote d'application** et le
  **détenteur de l'information**.
- Les permissions existent (`audit.configuration.lire`, `audit.consultations.lire`, ADR 0007) et les rôles sont des données du tenant
  (ST-69) : la plateforme est déjà conforme par configuration. Ce qui manque est la **démonstration** : aucun profil de démonstration ne
  représente le détenteur de l'information (ST-67 en compte six).
- Dans un établissement de santé, le détenteur de l'information est le gestionnaire responsable de la direction : le profil fictif
  **Gestionnaire PCI** (ST-67) reçoit ce rôle, sans permission clinique nouvelle.

## Critères d'acceptation
| ID | Critère | Test |
|---|---|---|
| CA-1 | Dans le contexte `demo`, le rôle fictif **Détenteur de l'information** détient `audit.configuration.lire` et `audit.consultations.lire`, et aucune permission de lecture d'un dossier patient. | `RolesDemonstrationTest` |
| CA-2 | Le profil de démonstration Gestionnaire PCI détient ce rôle ; le pilote détient déjà les deux permissions. | `RolesDemonstrationTest` |
| CA-3 | Aucun autre profil de démonstration ne lit le journal des consultations. | `RolesDemonstrationTest` |

## Conception
Nouveau changeset Liquibase du contexte `demo` (module `identite`) ; aucun code de production. Le guide
[connexion-demonstration.md](../../../connexion-demonstration.md) décrit le nouveau rôle.

## Statut
À réaliser.

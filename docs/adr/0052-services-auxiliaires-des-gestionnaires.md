# ADR 0052 — Services auxiliaires des gestionnaires rangés dans `commande/gestionnaire`, réservés aux gestionnaires

- **Statut :** Accepté (5 décembre 2026) · **Origine :** revue d'architecture de ST-36 b et ST-35 (classes « mal rangées »)
- **Précise :** [ADR 0002](0002-ddd-clean-architecture-paquets.md) (une responsabilité = un paquet),
  [ADR 0003](0003-cqrs-sans-event-sourcing.md) (CQRS)

## Contexte
Plusieurs gestionnaires d'un même module partagent un calcul qui lit des ports : attribution des cas aux unités, valeurs désignées
d'un catalogue, contexte d'un cas, fabrique de critères. Ces calculs sont portés par des classes suffixées `Gestionnaire`, sans méthode
`traiter`, placées dans `application/commande/gestionnaire`. On en compte 37 dans 10 modules.

La revue d'architecture a relevé que certaines ne servent qu'à des **requêtes**. C'est le cas de quatre classes d'`analytique` :
`AttributionVentilationGestionnaire`, `AttributionUnitesGestionnaire`, `AttributionInterventionsGestionnaire` et
`AttributionPathogenesGestionnaire`. Leur place dans un paquet de commandes paraît donc fausse.

La liste des paquets de l'ADR 0002 ne prévoit aucun paquet pour ces calculs. Les règles exécutables encadrent les deux paquets de
gestionnaires :
- `ResidenceTest` y range tout `…Gestionnaire` ;
- `ArchitectureTest#lecturesPaginees` impose que **toute méthode publique** d'un paquet `requete/gestionnaire` rende une `Page` ou un
  `Optional`.

## Options
1. **Déplacer les quatre classes dans `requete/gestionnaire`.** Écartée. Leurs méthodes et leurs enregistrements imbriqués
   (`Repartition`, `Ventilation`) rendent des tables d'agrégats internes, pas des lectures exposées. Il faudrait donc affaiblir
   `lecturesPaginees` ou les déguiser en `Page`. Le classement resterait en outre arbitraire pour les 33 autres classes partagées
   entre commandes et requêtes.
2. **Créer un paquet `application/service` et y déplacer les 37 classes.** Écartée pour l'instant. C'est un déplacement massif sans
   gain de comportement, qui touche 10 modules et leurs tests, à moins de trois semaines du dépôt de l'offre. L'option reste ouverte si le
   nombre de ces classes croît.
3. **Reconnaître ces classes comme « services auxiliaires » des gestionnaires, dans `commande/gestionnaire`, et rendre la règle
   exécutable.** **Retenue.**

## Décision
- Un **service auxiliaire** est une classe de `application/commande/gestionnaire` sans méthode `traiter`. Il porte un calcul partagé
  par les gestionnaires du module, commandes comme requêtes.
- Seuls les gestionnaires (de commande ou de requête) et l'assemblage (`infrastructure.config`) y accèdent : jamais l'API, un
  adaptateur, le domaine ni un autre module. La règle est exécutable : `ArchitectureTest#servicesAuxiliairesReservesAuxGestionnaires`.
- Un service auxiliaire n'est **pas** une lecture exposée : la règle de pagination ne s'y applique pas. La lecture exposée reste le
  gestionnaire de requête, qui rend une `Page` ou un `Optional`.

## Conséquences
- (+) Aucune règle affaiblie. Le classement actuel est explicite et vérifié, et un service auxiliaire ne peut plus fuir vers l'API.
- (−) Le nom du paquet (`commande`) ne dit pas que ces services servent aussi aux requêtes : c'est ce que précise le guide
  ([06-guide-ddd-clean-cqrs.md](../architecture/06-guide-ddd-clean-cqrs.md)).
- Une migration vers `application/service` (option 2) ferait l'objet d'un nouvel ADR, avec une règle `ResidenceTest` dédiée.

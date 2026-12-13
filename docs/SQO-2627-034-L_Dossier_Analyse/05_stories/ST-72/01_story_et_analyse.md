# ST-72 — Comparer tous les hôpitaux entre eux

| Épopée | Modules | Exigences |
|---|---|---|
| Analytique | `analytique` (mode de comparaison), client `analytique` (courbes comparées) | Réponse **E-133** (addenda 05), C-67 ; A.7.4, EF-008 ; WCAG 1.4.1, 1.1.1 |

## Récit
En tant que conseillère en prévention des infections, je veux comparer la courbe épidémique de tous les hôpitaux de la région sur une
même période, afin de repérer celui qui s'écarte des autres.

## Validation au regard du besoin
- **E-133** : « Il faut pouvoir comparer les hôpitaux entre eux. » ST-35 bornait la comparaison à **6** installations
  (`ModeComparaison.INSTALLATIONS_MAXIMUM`), au motif que des courbes superposées ne se distinguent plus au-delà. Santé Québec Outaouais
  compte plus de six hôpitaux : la borne empêche la comparaison demandée.
- La lisibilité reste un vrai problème (WCAG 1.4.1 : jamais la seule couleur) : au-delà de six séries, les motifs de trait s'épuisent.
  La réponse est de changer de **forme** d'affichage, pas de refuser la demande.

## Critères d'acceptation
| ID | Critère | Test |
|---|---|---|
| CA-1 | La comparaison accepte de 2 à **50** installations distinctes ; 50 est une borne technique (OWASP API4), au-delà de toute région. Au-delà ou en deçà : 400 sur `installationId`, message « Choisissez de 2 à 50 installations à comparer ». | `AnalytiqueDomaineComparaisonTest#doitExigerDeDeuxACinquanteInstallations`, `#doitAccepterCinquanteInstallations` |
| CA-2 | Jusqu'à 6 séries, le client superpose les courbes (inchangé). | `CourbesComparees.test.tsx` |
| CA-3 | Au-delà de 6 séries, le client affiche des **petits multiples** : une petite courbe par installation, à l'échelle commune, titrée par le nom de l'installation, dans une grille qui passe à une colonne sur téléphone. | `CourbesComparees.test.tsx`, `rangeesComparaison.test.ts`, E2E `st35-comparaison-courbes` |
| CA-4 | Le tableau des valeurs double toujours le graphique (une colonne par série) et défile horizontalement, focalisable et nommé, sous 768 px. | `CourbesComparees.test.tsx`, E2E aux 4 largeurs |
| CA-5 | axe-core à 0, aucune superposition ni défilement horizontal de la page aux 4 largeurs, avec 8 installations comparées. | E2E `st35-comparaison-courbes` |

## Conception
- `ModeComparaison.INSTALLATIONS_MAXIMUM` passe de 6 à 50, commentaire réécrit (borne de ressource, non fonctionnelle).
- Client : `CourbesComparees` choisit la forme selon le nombre de séries (`estEnPetitsMultiples`, règle de domaine testée) ; les petits
  multiples réutilisent `sommets` et l'échelle commune `maximumComparaison`.
- Messages fr-CA et en-CA (serveur et client) mis à jour.

## Statut
Livré le 13 décembre 2026.
- Serveur : `AnalytiqueDomaineComparaisonTest` 15, `ComparaisonCourbesControllerTest` 7, `ComparaisonCourbesTest` 10 — verts.
- Client : `CourbesComparees.test.tsx` (2, axe-core à 0 avec huit séries), `rangeesComparaison.test.ts` ; module `analytique` 91/91.
- E2E `st35-comparaison-courbes` : 16/16 aux 4 largeurs, dont le nouveau cas de huit hôpitaux.
- Composant modifié sans nouvel écran : pas de maquette nouvelle (UI de ST-35 inchangée jusqu'à six séries).

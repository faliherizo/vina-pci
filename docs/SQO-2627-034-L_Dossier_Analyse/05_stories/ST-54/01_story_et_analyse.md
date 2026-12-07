# ST-54 — Notes complémentaires et prélèvement d'origine des portages et précautions repris

| Épopée | Modules | Exigences |
|---|---|---|
| Interopérabilité, migration | `integration` (reprise, ST-47, ST-48), `alerte` (portage), `precaution` | Réponse D-99 (addenda 04) ; Q-120, Q-121 ; B.7.18 ; [ADR 0050](../../../adr/0050-reprise-du-systeme-maison-par-gabarit.md) |

## Récit
En tant que membre de l'équipe PCI, je veux retrouver sur un portage ou une précaution repris du système maison les **notes
complémentaires** et le **prélèvement d'origine** (date et résultat) qui l'accompagnaient, afin de poursuivre le suivi d'un usager au
nouvel épisode de soins sans rouvrir l'ancien système.

## Validation au regard du besoin
- **D-99** : le système maison porte, pour l'information PCI, « des notes complémentaires permettant de documenter l'évolution de la
  situation » et, pour les prélèvements, « les dates des prélèvements pertinents et résultats associés ». Le système conserve
  l'historique « afin que l'information puisse être consultée lors d'un nouvel épisode ».
- Livré par ST-47 et ST-48 : seuls l'agent ou le type, les dates et les motifs sont repris ; notes et prélèvement sont perdus.
- **Hypothèse Q-120** (sans réponse) : les notes sont un texte libre **consulté**, jamais modifié dans la plateforme (au plus 4 000
  caractères, sauts de ligne admis, aucun autre caractère de contrôle) ; elles ne servent à aucune règle.
- **Hypothèse Q-121** (sans réponse) : le prélèvement d'origine est une **date** et un **résultat** tel que l'écrit le système maison
  (au plus 100 caractères, ex. « POSITIF », « SARM détecté ») ; le micro-organisme est celui du portage, ou le motif de la précaution.
  Le résultat n'est pas traduit par une correspondance (MT-04) : c'est une donnée historique, non un code exploité.
- Les trois données sont **facultatives** et **absentes du gabarit** (inchangé) : le pilote les désigne dans la description des
  colonnes, comme l'identité de ST-53. Un portage ou une précaution saisis dans la plateforme n'en ont pas.
- Les notes peuvent contenir des renseignements de santé : elles ne paraissent dans **aucun journal, rapport de reprise ni
  `toString()`** ; elles sont lues sous la permission de lecture du portage ou de la précaution, et isolées par tenant (RLS).

## Critères d'acceptation
| ID | Critère | Test |
|---|---|---|
| CA-1 | Portages et précautions : NOTES, PRELEVEMENT (date) et RESULTAT sont des données facultatives désignables ; le gabarit publié est inchangé. | `ReprisePortagesDomaineTest#doitLireLOrigineDesignee`, `ReprisePrecautionsDomaineTest#doitLireLOrigineDesignee` |
| CA-2 | Notes de plus de 4 000 caractères ou résultat de plus de 100 (`integration.reprise.valeur-trop-longue`), caractère de contrôle autre qu'un saut de ligne ou une tabulation (`integration.reprise.notes-invalides`), date sans résultat ou l'inverse (`integration.reprise.prelevement-incomplet`), date illisible (`integration.csv.date-illisible`) : ligne rejetée avec son code. | `ReprisePortagesDomaineTest#doitRefuserUneOrigineInvalide`, `#doitBornerLesNotesA4000Caracteres` |
| CA-3 | Le portage repris conserve ses notes et son prélèvement ; la fiche du patient les montre sous le portage, repliés (« Origine (système maison) » : notes complémentaires, prélèvement d'origine). | `ReprendrePortageTest#doitConserverLOrigine`, `RepriseControllerTest#doitMontrerLOrigineDUnPortageRepris`, `OrigineReprise.test.tsx`, `PagePortagesPatient.test.tsx` |
| CA-4 | La précaution reprise conserve ses notes et son prélèvement, y compris après sa levée ; la fiche les montre sous la précaution. | `ReprendrePrecautionTest#doitConserverLOrigine`, `PrecautionRepositoryContrat#doitConserverLOrigineApresLaLevee` (doublure et PostgreSQL), `ReprisePrecautionsControllerTest#doitMontrerLOrigineDUnePrecautionReprise`, `PagePrecautionsPatient.test.tsx` |
| CA-5 | Un doublon (relance) ne modifie pas l'origine déjà conservée. | `ReprendrePortageTest#doitIgnorerLOrigineDUnDoublon` |
| CA-6 | Aucune note ni résultat dans un rapport de reprise, un journal ou un `toString()`. | `ReprisePortagesDomaineTest#doitTaireLOrigine` ; `toString()` masqués de `OrigineReprise`, `OriginePortage`, `OriginePrecaution`, des vues et réponses |
| CA-7 | Écran UI-91 : la description propose « notes complémentaires », « date du prélèvement d'origine » et « résultat du prélèvement d'origine » (facultatives) pour portages et précautions. WCAG 2.2 AA. | `descriptionReprise.test.ts` |

## Conception
- `integration` : `ChampPortageRepris` et `ChampPrecautionReprise` reçoivent `NOTES` (4 000), `PRELEVEMENT` (30), `RESULTAT` (100) ;
  `LectureOrigine` lit `OrigineReprise` (notes ; prélèvement = date et résultat) ; avec l'identité de ST-53, elle forme les
  `ComplementsRepris` d'une ligne lue, transmis dans `PortageReprisVue.Origine` / `PrecautionReprisVue.Origine` (types neutres ; un
  constructeur sans origine garde les appels existants).
- `alerte` : objet valeur `OriginePortage` ; `PortageRepository#annoter` ; colonnes `origine_*` ajoutées à `alerte.portage`
  (changeset `pci:alerte:003-origine-reprise`) — sûr, car la levée d'un portage modifie l'entité gérée champ par champ.
- `precaution` : objet valeur `OriginePrecaution` ; `PrecautionRepository#annoter` ; **table distincte** `precaution.origine_reprise`
  (clé `(locataire_id, id)`, clé étrangère vers la précaution, RLS forcée, `SELECT, INSERT` seulement) — la mise à jour d'une
  précaution réécrit sa ligne entière (`merge`), qui aurait effacé des colonnes d'origine.
- L'origine n'est écrite que pour une ligne **reprise** (jamais pour un doublon) et seulement si elle porte une donnée. `PortageVue`,
  `PrecautionVue` et leurs réponses API reçoivent `origine` (nulle sinon).
- Client : composant commun `OrigineReprise` (`<details>` natif replié, résumé de 44 px, notes en `pre-line`) sous l'agent d'un portage
  et le type d'une précaution.

## Hors de cette story
- Saisie ou modification de notes dans la plateforme (les formulaires configurables de MT-04 couvrent la documentation courante).

import { useTranslation } from "react-i18next";
import { NavigationListe } from "../../../commun/ui/composant/NavigationListe";
import { useListePaginee } from "../../../commun/ui/composant/useListePaginee";
import type { Indicateur, ParametresAnalytique } from "../../domaine/modele/Analytique";
import { LigneIndicateur, libelleIndicateur } from "./LigneIndicateur";

interface Proprietes {
  readonly indicateurs: readonly Indicateur[];
  readonly parametres: ParametresAnalytique;
  readonly onReviser: (indicateur: Indicateur) => void;
}

/** Indicateurs du tenant (règle 1) : définition lisible (programme, états, dénominateur, multiplicateur) et version. */
export function TableauIndicateurs({ indicateurs, parametres, onReviser }: Proprietes) {
  const { t, i18n } = useTranslation();
  const liste = useListePaginee(indicateurs, (indicateur) => libelleIndicateur(indicateur, i18n.language));
  return (
    <NavigationListe libelle={t("analytique.indicateurs.liste")} liste={liste} total={indicateurs.length}>
      <table>
        <caption>{t("analytique.indicateurs.liste")}</caption>
        <thead>
          <tr>
            <th scope="col">{t("analytique.indicateurs.indicateur")}</th>
            <th scope="col">{t("analytique.formule.programme")}</th>
            <th scope="col">{t("analytique.formule.etats")}</th>
            <th scope="col">{t("analytique.formule.denominateur")}</th>
            <th scope="col">{t("analytique.formule.multiplicateur")}</th>
            <th scope="col">{t("analytique.indicateurs.version")}</th>
            <th scope="col">{t("analytique.indicateurs.actions")}</th>
          </tr>
        </thead>
        <tbody>
          {liste.visibles.map((indicateur) => (
            <LigneIndicateur key={indicateur.id} indicateur={indicateur} parametres={parametres} onReviser={onReviser} />
          ))}
        </tbody>
      </table>
    </NavigationListe>
  );
}

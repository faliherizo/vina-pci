import { useTranslation } from "react-i18next";
import { libelleTraduit } from "../../../commun/domaine/regle/libelleTraduit";
import type { Indicateur, ParametresAnalytique } from "../../domaine/modele/Analytique";
import { libelleValeur } from "../../domaine/regle/libelleAnalytique";

interface Proprietes {
  readonly indicateur: Indicateur;
  readonly parametres: ParametresAnalytique;
  readonly onReviser: (indicateur: Indicateur) => void;
}

/** « code — libellé » d'un indicateur dans la langue demandée. */
export function libelleIndicateur(indicateur: Indicateur, langue: string): string {
  return `${indicateur.code} — ${libelleTraduit(indicateur.libelles, langue, indicateur.code)}`;
}

/** Définition lisible d'un indicateur : programme, états retenus (aucun : tous), dénominateur, multiplicateur, version. */
export function LigneIndicateur({ indicateur, parametres, onReviser }: Proprietes) {
  const { t, i18n } = useTranslation();
  const { formule } = indicateur;
  const etats = formule.etats.length === 0 ? t("analytique.formule.tousEtats")
    : formule.etats.map((etat) => libelleValeur(parametres.etats, etat, i18n.language)).join(", ");
  return (
    <tr>
      <th scope="row">{libelleIndicateur(indicateur, i18n.language)}</th>
      <td>{libelleValeur(parametres.programmes, formule.programmeId, i18n.language)}</td>
      <td>{etats}</td>
      <td>{formule.typeExpositionId === null ? t(`analytique.denominateur.${formule.denominateur}`)
        : libelleValeur(parametres.typesExposition, formule.typeExpositionId, i18n.language)}</td>
      <td>{formule.multiplicateur}</td>
      <td>{indicateur.version}</td>
      <td>
        <button type="button" onClick={() => { onReviser(indicateur); }}>{t("analytique.indicateurs.reviser", { code: indicateur.code })}</button>
      </td>
    </tr>
  );
}

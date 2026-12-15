import { useTranslation } from "react-i18next";
import type { CompteOdbc } from "../../domaine/modele/CompteOdbc";

interface Proprietes {
  readonly compte: CompteOdbc;
  readonly date: (instant: string | null) => string;
  readonly onRenouveler: (compte: CompteOdbc) => void;
  readonly onRevoquer: (compte: CompteOdbc) => void;
}

/** Un compte ODBC actif : rotation du mot de passe pour un compte MOT_DE_PASSE seulement (ST-77), révocation pour tous. */
export function LigneCompteOdbc({ compte, date, onRenouveler, onRevoquer }: Proprietes) {
  const { t } = useTranslation();
  return (
    <tr>
      <th scope="row">{compte.libelle}</th>
      <td>{compte.nom}</td>
      <td>{t(`comptesOdbc.mode.${compte.mode}`)}</td>
      <td>{date(compte.creeLe)}</td>
      <td>{date(compte.renouveleLe)}</td>
      <td>
        {compte.mode === "MOT_DE_PASSE" && (
          <button type="button" onClick={() => onRenouveler(compte)}>{t("comptesOdbc.renouveler", { libelle: compte.libelle })}</button>
        )}
        <button type="button" onClick={() => onRevoquer(compte)}>{t("comptesOdbc.revoquer", { libelle: compte.libelle })}</button>
      </td>
    </tr>
  );
}

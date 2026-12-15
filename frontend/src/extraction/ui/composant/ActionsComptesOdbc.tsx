import { useTranslation } from "react-i18next";
import type { ComptesOdbc } from "../../domaine/modele/CompteOdbc";

interface Proprietes {
  readonly donnees: ComptesOdbc;
  readonly onCreer: () => void;
  readonly onRattacher: () => void;
}

/**
 * Gestes de création offerts par l'installation (ST-77) : compte à mot de passe, identité Entra ID, ou les deux ; tous deux bloqués,
 * avec leur explication, quand le plafond est atteint (ST-74).
 */
export function ActionsComptesOdbc({ donnees, onCreer, onRattacher }: Proprietes) {
  const { t } = useTranslation();
  const estAuPlafond = donnees.comptes.length >= donnees.plafond;
  return (
    <>
      <p className="actions">
        {donnees.modesOfferts.includes("MOT_DE_PASSE") && (
          <button type="button" disabled={estAuPlafond} onClick={onCreer}>{t("comptesOdbc.creer")}</button>
        )}
        {donnees.modesOfferts.includes("ENTRA") && (
          <button type="button" disabled={estAuPlafond} onClick={onRattacher}>{t("comptesOdbc.entra.ouvrir")}</button>
        )}
      </p>
      {estAuPlafond && <p>{t("comptesOdbc.plafond", { plafond: donnees.plafond })}</p>}
    </>
  );
}

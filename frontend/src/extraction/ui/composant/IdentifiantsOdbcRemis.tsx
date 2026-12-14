import { useId } from "react";
import { useTranslation } from "react-i18next";
import type { CompteOdbcEmis, PointAccesOdbc } from "../../domaine/modele/CompteOdbc";
import { chaineConnexionOdbc } from "../../domaine/regle/chaineConnexionOdbc";

interface Proprietes {
  readonly emis: CompteOdbcEmis;
  readonly pointAcces: PointAccesOdbc;
}

/** Identifiants d'un compte ODBC, montrés une seule fois (ST-74), avec la chaîne de connexion prête à coller dans Excel ou Power BI. */
export function IdentifiantsOdbcRemis({ emis, pointAcces }: Proprietes) {
  const { t } = useTranslation();
  const idNom = useId();
  const idMotDePasse = useId();
  const idChaine = useId();
  return (
    <>
      <p role="status"><strong>{t("comptesOdbc.remis.avertissement")}</strong></p>
      <label htmlFor={idNom}>{t("comptesOdbc.remis.nom")}</label>
      <input id={idNom} readOnly value={emis.nom} />
      <label htmlFor={idMotDePasse}>{t("comptesOdbc.remis.motDePasse")}</label>
      <input id={idMotDePasse} readOnly value={emis.motDePasse} />
      <label htmlFor={idChaine}>{t("comptesOdbc.remis.chaine")}</label>
      <textarea id={idChaine} readOnly rows={4} value={chaineConnexionOdbc(pointAcces, emis)} />
      <p>{t("comptesOdbc.remis.schema", { schema: pointAcces.schema })}</p>
    </>
  );
}

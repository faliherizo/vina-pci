import { useTranslation } from "react-i18next";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { useDesignation, useReferentielDesignation } from "../../application/cas-utilisation/useTransmission";
import { DesignationTransmission } from "../composant/DesignationTransmission";
import { SectionFile } from "../composant/SectionFile";

/** Transmissions vers les destinations externes (ST-07 a, UI-52) : déclencheur désigné par le tenant, puis file paginée. */
export function PageTransmissions() {
  const { t } = useTranslation();
  const referentiel = useReferentielDesignation();
  const designation = useDesignation();
  const erreur = referentiel.error ?? designation.error;
  const estPret = referentiel.data !== undefined && designation.data !== undefined;
  return (
    <main>
      <h1>{t("transmission.titre")}</h1>
      <p>{t("transmission.explication")}</p>
      {!estPret && erreur === null && <p role="status">{t("commun.chargement")}</p>}
      {erreur !== null && <AlerteErreur erreur={erreur} />}
      {referentiel.data !== undefined && designation.data !== undefined && (
        <DesignationTransmission referentiel={referentiel.data} designation={designation.data} />
      )}
      <SectionFile />
    </main>
  );
}

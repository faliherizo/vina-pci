import { useState } from "react";
import { useTranslation } from "react-i18next";
import { libelleTraduit } from "../../../commun/domaine/regle/libelleTraduit";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { useParametresAlerte } from "../../application/cas-utilisation/useLecturesAlerte";
import type { ParametresAlerte } from "../../domaine/modele/Alerte";
import { ModaleParametresAlerte } from "../modale/ModaleParametresAlerte";

const ROLES = [["catalogueAgentsId", "agents"], ["catalogueMotifsFinId", "motifsFin"]] as const;

function Designations({ parametres }: { readonly parametres: ParametresAlerte }) {
  const { t, i18n } = useTranslation();
  const nom = (id: string | null) => {
    const catalogue = parametres.catalogues.find((candidat) => candidat.id === id);
    return catalogue === undefined ? t("alerte.aucun")
      : `${catalogue.code} — ${libelleTraduit(catalogue.libelles, i18n.language, catalogue.code)}`;
  };
  return (
    <dl>
      {ROLES.map(([champ, role]) => (
        <div key={champ}>
          <dt>{t(`alerte.parametres.catalogue.${role}`)}</dt>
          <dd>{nom(parametres[champ])}</dd>
        </div>
      ))}
    </dl>
  );
}

/** Paramètres des alertes (ST-05) : catalogues des agents (BMR) et des motifs de fin désignés par le tenant. */
export function PageParametresAlerte() {
  const { t } = useTranslation();
  const parametres = useParametresAlerte();
  const [estModification, setEstModification] = useState(false);
  return (
    <main>
      <h1>{t("alerte.parametres.titre")}</h1>
      <p>{t("alerte.parametres.explication")}</p>
      {parametres.isPending && <p role="status">{t("commun.chargement")}</p>}
      {parametres.isError && <AlerteErreur erreur={parametres.error} />}
      {parametres.data !== undefined && (
        <>
          <Designations parametres={parametres.data} />
          <button type="button" onClick={() => setEstModification(true)}>{t("alerte.parametres.modifier")}</button>
          {estModification && <ModaleParametresAlerte parametres={parametres.data} onFermer={() => setEstModification(false)} />}
        </>
      )}
    </main>
  );
}

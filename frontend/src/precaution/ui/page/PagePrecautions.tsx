import { useState } from "react";
import { useTranslation } from "react-i18next";
import { libelleTraduit } from "../../../commun/domaine/regle/libelleTraduit";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { useParametresPrecaution } from "../../application/cas-utilisation/useLecturesPrecaution";
import type { ParametresPrecaution } from "../../domaine/modele/Precaution";
import { ModaleParametresPrecaution } from "../modale/ModaleParametresPrecaution";

const ROLES = [["catalogueTypesId", "types"], ["catalogueMotifsId", "motifs"], ["catalogueMotifsLeveeId", "motifsLevee"]] as const;

function Designations({ parametres }: { readonly parametres: ParametresPrecaution }) {
  const { t, i18n } = useTranslation();
  const nom = (id: string | null) => {
    const catalogue = parametres.catalogues.find((candidat) => candidat.id === id);
    return catalogue === undefined ? t("precaution.aucun")
      : `${catalogue.code} — ${libelleTraduit(catalogue.libelles, i18n.language, catalogue.code)}`;
  };
  return (
    <dl>
      {ROLES.map(([champ, role]) => (
        <div key={champ}>
          <dt>{t(`precaution.parametres.catalogue.${role}`)}</dt>
          <dd>{nom(parametres[champ])}</dd>
        </div>
      ))}
    </dl>
  );
}

/** Paramètres des précautions (ST-04, CA-7) : catalogues des types, motifs et motifs de levée désignés par le tenant. */
export function PagePrecautions() {
  const { t } = useTranslation();
  const parametres = useParametresPrecaution();
  const [estModification, setEstModification] = useState(false);
  return (
    <main>
      <h1>{t("precaution.parametres.titre")}</h1>
      <p>{t("precaution.parametres.explication")}</p>
      {parametres.isPending && <p role="status">{t("commun.chargement")}</p>}
      {parametres.isError && <AlerteErreur erreur={parametres.error} />}
      {parametres.data !== undefined && (
        <>
          <Designations parametres={parametres.data} />
          <button type="button" onClick={() => setEstModification(true)}>{t("precaution.parametres.modifier")}</button>
          {estModification && <ModaleParametresPrecaution parametres={parametres.data} onFermer={() => setEstModification(false)} />}
        </>
      )}
    </main>
  );
}

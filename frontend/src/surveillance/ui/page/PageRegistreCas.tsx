import { useState } from "react";
import { useTranslation } from "react-i18next";
import { RangeeIndicateurs } from "../../../commun/ui/composant/Indicateurs";
import { IndicateurCasSuivis } from "../composant/IndicateursCas";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { Pagination } from "../../../commun/ui/composant/Pagination";
import {
  useInstallationsCas, usePageCas, useParametresSurveillance,
} from "../../application/cas-utilisation/useLecturesSurveillance";
import type { InstallationCas, ParametresSurveillance } from "../../domaine/modele/Surveillance";
import { TableauCas } from "../composant/TableauCas";
import { ModaleDecisionCas } from "../modale/ModaleDecisionCas";

interface Ouvert {
  readonly cas: string;
  readonly titre: string;
}

interface Proprietes {
  readonly parametres: ParametresSurveillance;
  readonly installations: readonly InstallationCas[];
  readonly onOuvrir: (ouvert: Ouvert) => void;
}

function Registre({ parametres, installations, onOuvrir }: Proprietes) {
  const { t } = useTranslation();
  const [page, setPage] = useState(1);
  const cas = usePageCas(page, null);
  if (cas.isPending) return <p role="status">{t("commun.chargement")}</p>;
  if (cas.isError) return <AlerteErreur erreur={cas.error} />;
  if (cas.data.elements.length === 0) return <p>{t("surveillance.cas.aucun")}</p>;
  return (
    <>
      <TableauCas titre={t("surveillance.cas.titre")} cas={cas.data.elements} parametres={parametres} installations={installations}
        avecFiche action={(ligne, programme) => {
          const libelle = t("surveillance.cas.action.ouvrir", { programme, debut: ligne.debut });
          return { libelle, onActiver: () => onOuvrir({ cas: ligne.id, titre: t("surveillance.cas.decision.titre",
            { programme, debut: ligne.debut }) }) };
        }} />
      <Pagination page={cas.data.page} totalPages={cas.data.totalPages} onChanger={setPage} />
    </>
  );
}

/** Registre des cas de la portée (ST-02, UI-38) : décision et historique en modale `<dialog>`. */
export function PageRegistreCas() {
  const { t } = useTranslation();
  const parametres = useParametresSurveillance();
  const installations = useInstallationsCas().data ?? [];
  const [ouvert, setOuvert] = useState<Ouvert | null>(null);
  return (
    <main>
      <h1>{t("surveillance.cas.titre")}</h1>
      <p>{t("surveillance.cas.explication")}</p>
      <RangeeIndicateurs libelle={t("surveillance.indicateur.titre")}><IndicateurCasSuivis /></RangeeIndicateurs>
      {parametres.isPending && <p role="status">{t("commun.chargement")}</p>}
      {parametres.isError && <AlerteErreur erreur={parametres.error} />}
      {parametres.data !== undefined && (
        <>
          <Registre parametres={parametres.data} installations={installations} onOuvrir={setOuvert} />
          {ouvert !== null && <ModaleDecisionCas cas={ouvert.cas} titre={ouvert.titre} parametres={parametres.data}
            onFermer={() => setOuvert(null)} />}
        </>
      )}
    </main>
  );
}

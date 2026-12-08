import { useState } from "react";
import { useTranslation } from "react-i18next";
import { useParams } from "react-router";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { Pagination } from "../../../commun/ui/composant/Pagination";
import {
  useInstallationsCas, usePageCas, useParametresSurveillance,
} from "../../application/cas-utilisation/useLecturesSurveillance";
import type { Cas, InstallationCas, ParametresSurveillance } from "../../domaine/modele/Surveillance";
import { estModifiable } from "../../domaine/regle/workflow";
import { TableauCas } from "../composant/TableauCas";
import { ModaleCorrectionCas } from "../modale/ModaleCorrectionCas";
import { ModaleDeclarationCas } from "../modale/ModaleDeclarationCas";

interface Proprietes {
  readonly patient: string;
  readonly parametres: ParametresSurveillance;
  readonly installations: readonly InstallationCas[];
  readonly onCorriger: (cas: Cas) => void;
}

function ListeCas({ patient, parametres, installations, onCorriger }: Proprietes) {
  const { t } = useTranslation();
  const [page, setPage] = useState(1);
  const cas = usePageCas(page, patient);
  if (cas.isPending) return <p role="status">{t("commun.chargement")}</p>;
  if (cas.isError) return <AlerteErreur erreur={cas.error} />;
  if (cas.data.elements.length === 0) return <p>{t("surveillance.cas.patient.aucun")}</p>;
  return (
    <>
      <TableauCas titre={t("surveillance.cas.patient.titre")} cas={cas.data.elements} parametres={parametres}
        installations={installations} avecFiche={false} patient={patient}
        action={(ligne, programme) => (estModifiable(ligne) ? { onActiver: () => onCorriger(ligne),
          libelle: t("surveillance.cas.action.corriger", { programme, debut: ligne.debut }) } : null)} />
      <Pagination libelle={t("surveillance.cas.patient.titre")} page={cas.data.page} totalPages={cas.data.totalPages} onChanger={setPage} />
    </>
  );
}

type Modale = { readonly nature: "declaration" } | { readonly nature: "correction"; readonly cas: Cas };

/**
 * Cas de surveillance du patient (ST-02, CA-5, CA-6), composée dans la fiche patient par les routes : déclaration manuelle et
 * correction avant décision en modales `<dialog>`.
 */
export function PageCasPatient() {
  const { t } = useTranslation();
  const { id = "" } = useParams();
  const parametres = useParametresSurveillance();
  const installations = useInstallationsCas().data ?? [];
  const [modale, setModale] = useState<Modale | null>(null);
  return (
    <section aria-labelledby="titre-cas-patient">
      <h3 id="titre-cas-patient">{t("surveillance.cas.patient.titre")}</h3>
      {parametres.isPending && <p role="status">{t("commun.chargement")}</p>}
      {parametres.isError && <AlerteErreur erreur={parametres.error} />}
      {parametres.data !== undefined && (
        <>
          <button type="button" onClick={() => setModale({ nature: "declaration" })}>{t("surveillance.cas.patient.declarer")}</button>
          <ListeCas patient={id} parametres={parametres.data} installations={installations}
            onCorriger={(cas) => setModale({ nature: "correction", cas })} />
          {modale?.nature === "declaration" && <ModaleDeclarationCas patient={id} parametres={parametres.data}
            installations={installations} onFermer={() => setModale(null)} />}
          {modale?.nature === "correction" && <ModaleCorrectionCas cas={modale.cas} parametres={parametres.data}
            installations={installations} onFermer={() => setModale(null)} />}
        </>
      )}
    </section>
  );
}

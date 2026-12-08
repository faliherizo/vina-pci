import { useState } from "react";
import { useTranslation } from "react-i18next";
import { useParams } from "react-router";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { Pagination } from "../../../commun/ui/composant/Pagination";
import { useInstallationsGerees, useParametresPrecaution, usePrecautions } from "../../application/cas-utilisation/useLecturesPrecaution";
import type { InstallationGeree, ParametresPrecaution, Precaution } from "../../domaine/modele/Precaution";
import { TableauPrecautions } from "../composant/TableauPrecautions";
import { ModaleDeclarationPrecaution } from "../modale/ModaleDeclarationPrecaution";
import { ModaleLeveePrecaution } from "../modale/ModaleLeveePrecaution";

interface Proprietes {
  readonly patient: string;
  readonly parametres: ParametresPrecaution;
  readonly installations: readonly InstallationGeree[];
  readonly onLever: (precaution: Precaution, libelle: string) => void;
}

/** Précautions du patient, paginées côté serveur (ST-04, CA-4 : seules celles de la portée sont listées). */
function ListePrecautions({ patient, parametres, installations, onLever }: Proprietes) {
  const { t } = useTranslation();
  const [page, setPage] = useState(1);
  const precautions = usePrecautions(patient, page);
  if (precautions.isPending) return <p role="status">{t("commun.chargement")}</p>;
  if (precautions.isError) return <AlerteErreur erreur={precautions.error} />;
  if (precautions.data.elements.length === 0) return <p>{t("precaution.aucune")}</p>;
  return (
    <>
      <TableauPrecautions precautions={precautions.data.elements} parametres={parametres} installations={installations}
        onLever={onLever} patient={patient} />
      <Pagination libelle={t("precaution.titre")} page={precautions.data.page} totalPages={precautions.data.totalPages} onChanger={setPage} />
    </>
  );
}

type Modale = { readonly nature: "declaration" } | { readonly nature: "levee"; readonly precaution: string; readonly libelle: string };

/**
 * Précautions du patient (ST-04, UI-36), composée dans la fiche patient par les routes : liste dans la portée, déclaration et
 * levée en modales `<dialog>`.
 */
export function PagePrecautionsPatient() {
  const { t } = useTranslation();
  const { id = "" } = useParams();
  const parametres = useParametresPrecaution();
  const installations = useInstallationsGerees().data ?? [];
  const [modale, setModale] = useState<Modale | null>(null);
  return (
    <section aria-labelledby="titre-precautions">
      <h3 id="titre-precautions">{t("precaution.titre")}</h3>
      {parametres.isPending && <p role="status">{t("commun.chargement")}</p>}
      {parametres.isError && <AlerteErreur erreur={parametres.error} />}
      {parametres.data !== undefined && (
        <>
          <button type="button" onClick={() => setModale({ nature: "declaration" })}>{t("precaution.action.declarer")}</button>
          <ListePrecautions patient={id} parametres={parametres.data} installations={installations}
            onLever={(precaution, libelle) => setModale({ nature: "levee", precaution: precaution.id, libelle })} />
          {modale?.nature === "declaration" && (
            <ModaleDeclarationPrecaution patient={id} parametres={parametres.data} installations={installations}
              onFermer={() => setModale(null)} />
          )}
          {modale?.nature === "levee" && (
            <ModaleLeveePrecaution patient={id} precaution={modale.precaution} libelle={modale.libelle} parametres={parametres.data}
              onFermer={() => setModale(null)} />
          )}
        </>
      )}
    </section>
  );
}

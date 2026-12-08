import { useState } from "react";
import { useTranslation } from "react-i18next";
import { useParams } from "react-router";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { Pagination } from "../../../commun/ui/composant/Pagination";
import {
  useExpositions, useInstallationsExposition, useParametresExposition,
} from "../../application/cas-utilisation/useLecturesExposition";
import type { Exposition, InstallationExposition, ParametresExposition } from "../../domaine/modele/Exposition";
import { TableauExpositions } from "../composant/TableauExpositions";
import { ModaleDeclarationExposition } from "../modale/ModaleDeclarationExposition";
import { ModaleRetraitExposition } from "../modale/ModaleRetraitExposition";

interface Proprietes {
  readonly patient: string;
  readonly parametres: ParametresExposition;
  readonly installations: readonly InstallationExposition[];
  readonly onRetirer: (exposition: Exposition, type: string) => void;
}

function ListeExpositions({ patient, ...autres }: Proprietes) {
  const { t } = useTranslation();
  const [page, setPage] = useState(1);
  const expositions = useExpositions(patient, page);
  if (expositions.isPending) return <p role="status">{t("commun.chargement")}</p>;
  if (expositions.isError) return <AlerteErreur erreur={expositions.error} />;
  if (expositions.data.elements.length === 0) return <p>{t("exposition.aucune")}</p>;
  return (
    <>
      <TableauExpositions expositions={expositions.data.elements} patient={patient} {...autres} />
      <Pagination libelle={t("exposition.titre")} page={expositions.data.page} totalPages={expositions.data.totalPages} onChanger={setPage} />
    </>
  );
}

type Modale = { readonly nature: "declaration" } | { readonly nature: "retrait"; readonly exposition: string; readonly type: string };

/** Expositions du patient (ST-03 bis, règles 1 et 2), composées dans la fiche patient : déclaration et retrait en modales. */
export function PageExpositionsPatient() {
  const { t } = useTranslation();
  const { id = "" } = useParams();
  const parametres = useParametresExposition();
  const installations = useInstallationsExposition().data ?? [];
  const [modale, setModale] = useState<Modale | null>(null);
  return (
    <section aria-labelledby="titre-expositions">
      <h3 id="titre-expositions">{t("exposition.titre")}</h3>
      {parametres.isPending && <p role="status">{t("commun.chargement")}</p>}
      {parametres.isError && <AlerteErreur erreur={parametres.error} />}
      {parametres.data !== undefined && (
        <>
          <button type="button" onClick={() => setModale({ nature: "declaration" })}>{t("exposition.declarer")}</button>
          <ListeExpositions patient={id} parametres={parametres.data} installations={installations}
            onRetirer={(exposition, type) => setModale({ nature: "retrait", exposition: exposition.id, type })} />
          {modale?.nature === "declaration" && <ModaleDeclarationExposition patient={id} parametres={parametres.data}
            installations={installations} onFermer={() => setModale(null)} />}
          {modale?.nature === "retrait" && <ModaleRetraitExposition patient={id} exposition={modale.exposition} type={modale.type}
            onFermer={() => setModale(null)} />}
        </>
      )}
    </section>
  );
}

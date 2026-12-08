import { useState } from "react";
import { useTranslation } from "react-i18next";
import { useParams } from "react-router";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { Pagination } from "../../../commun/ui/composant/Pagination";
import { useEvenementsPatient, useFormulairesSaisie, useInstallationsEvenement } from "../../application/cas-utilisation/useEvenements";
import { TableauEvenements } from "../composant/TableauEvenements";
import { ModaleSaisieEvenement } from "../modale/ModaleSaisieEvenement";

function ListeEvenements({ patient }: { readonly patient: string }) {
  const { t } = useTranslation();
  const [page, setPage] = useState(1);
  const evenements = useEvenementsPatient(patient, page);
  if (evenements.isPending) return <p role="status">{t("commun.chargement")}</p>;
  if (evenements.isError) return <AlerteErreur erreur={evenements.error} />;
  if (evenements.data.elements.length === 0) return <p>{t("evenement.aucun")}</p>;
  return (
    <>
      <TableauEvenements evenements={evenements.data.elements} />
      <Pagination libelle={t("evenement.titre")} page={evenements.data.page} totalPages={evenements.data.totalPages} onChanger={setPage} />
    </>
  );
}

/** Événements de la fiche patient (MT-06 b, UI-18) : liste paginée et saisie en modale selon les formulaires publiés. */
export function PageEvenementsPatient() {
  const { t } = useTranslation();
  const { id = "" } = useParams();
  const formulaires = useFormulairesSaisie().data ?? [];
  const installations = useInstallationsEvenement().data ?? [];
  const [saisie, setSaisie] = useState(false);
  return (
    <section aria-labelledby="titre-evenements">
      <h3 id="titre-evenements">{t("evenement.titre")}</h3>
      <button type="button" disabled={formulaires.length === 0} onClick={() => { setSaisie(true); }}>{t("evenement.saisir")}</button>
      <ListeEvenements patient={id} />
      {saisie && <ModaleSaisieEvenement patient={id} formulaires={formulaires} installations={installations}
        onFermer={() => { setSaisie(false); }} />}
    </section>
  );
}

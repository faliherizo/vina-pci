import { useState } from "react";
import { useTranslation } from "react-i18next";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { Pagination } from "../../../commun/ui/composant/Pagination";
import { useRegistreLocataires } from "../../application/cas-utilisation/useLecturesPlateforme";
import { SANS_FILTRES, type FiltresRegistre } from "../../domaine/modele/Locataire";
import { FormulaireFiltresRegistre } from "../composant/FormulaireFiltresRegistre";
import { TableauLocataires } from "../composant/TableauLocataires";
import { ModaleInscriptionLocataire } from "../modale/ModaleInscriptionLocataire";

/** Console de la plateforme (MT-01 bis, UI-50) : registre paginé et filtrable (ST-65) des tenants, inscription en modale. */
export function PageLocataires() {
  const { t } = useTranslation();
  const [page, setPage] = useState(1);
  const [inscription, setInscription] = useState(false);
  const [filtres, setFiltres] = useState<FiltresRegistre>(SANS_FILTRES);
  const registre = useRegistreLocataires(page, filtres);
  const estFiltre = filtres.recherche.trim() !== "" || filtres.statut !== null;
  return (
    <main>
      <h1>{t("plateforme.registre.titre")}</h1>
      <p>{t("plateforme.registre.explication")}</p>
      <div className="actions"><button type="button" className="principal" onClick={() => { setInscription(true); }}>
        {t("plateforme.inscription.titre")}</button></div>
      <FormulaireFiltresRegistre filtres={filtres} onFiltrer={(nouveaux) => { setFiltres(nouveaux); setPage(1); }} />
      {registre.isPending && <p role="status">{t("commun.chargement")}</p>}
      {registre.isError && <AlerteErreur erreur={registre.error} />}
      {registre.data?.total === 0 && <p role="status">{t(estFiltre ? "plateforme.filtres.aucun" : "plateforme.registre.aucun")}</p>}
      {registre.data !== undefined && registre.data.total > 0 && (
        <>
          <TableauLocataires locataires={registre.data.elements} />
          <Pagination libelle={t("plateforme.registre.titre")} page={registre.data.page} totalPages={registre.data.totalPages} onChanger={setPage} />
        </>
      )}
      {inscription && <ModaleInscriptionLocataire onFermer={() => { setInscription(false); }} />}
    </main>
  );
}

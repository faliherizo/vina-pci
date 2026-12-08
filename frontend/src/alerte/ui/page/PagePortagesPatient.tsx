import { useState } from "react";
import { useTranslation } from "react-i18next";
import { Link, useParams } from "react-router";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { Pagination } from "../../../commun/ui/composant/Pagination";
import { useParametresAlerte, usePortages } from "../../application/cas-utilisation/useLecturesAlerte";
import type { ParametresAlerte, Portage } from "../../domaine/modele/Alerte";
import { TableauPortages } from "../composant/TableauPortages";
import { ModaleDeclarationPortage } from "../modale/ModaleDeclarationPortage";
import { ModaleLeveePortage } from "../modale/ModaleLeveePortage";

interface Proprietes {
  readonly patient: string;
  readonly parametres: ParametresAlerte;
  readonly onLever: (portage: Portage, agent: string) => void;
}

function ListePortages({ patient, parametres, onLever }: Proprietes) {
  const { t } = useTranslation();
  const [page, setPage] = useState(1);
  const portages = usePortages(patient, page);
  if (portages.isPending) return <p role="status">{t("commun.chargement")}</p>;
  if (portages.isError) return <AlerteErreur erreur={portages.error} />;
  if (portages.data.elements.length === 0) return <p>{t("alerte.portage.aucun")}</p>;
  return (
    <>
      <TableauPortages portages={portages.data.elements} parametres={parametres} onLever={onLever} patient={patient} />
      <Pagination libelle={t("alerte.portage.titre")} page={portages.data.page} totalPages={portages.data.totalPages} onChanger={setPage} />
    </>
  );
}

type Modale = { readonly nature: "declaration" } | { readonly nature: "levee"; readonly portage: string; readonly agent: string };

/** Statut porteur du patient (ST-05, règle 1), composé dans la fiche patient : déclaration et levée en modales `<dialog>`. */
export function PagePortagesPatient() {
  const { t } = useTranslation();
  const { id = "" } = useParams();
  const parametres = useParametresAlerte();
  const [modale, setModale] = useState<Modale | null>(null);
  return (
    <section aria-labelledby="titre-portages">
      <h3 id="titre-portages">{t("alerte.portage.titre")}</h3>
      {parametres.isPending && <p role="status">{t("commun.chargement")}</p>}
      {parametres.isError && <AlerteErreur erreur={parametres.error} />}
      {parametres.data !== undefined && (
        <>
          <button type="button" onClick={() => setModale({ nature: "declaration" })}>{t("alerte.portage.declarer")}</button>
          <Link to={`/patients/${encodeURIComponent(id)}/contacts`}>{t("alerte.contact.lien")}</Link>
          <ListePortages patient={id} parametres={parametres.data}
            onLever={(portage, agent) => setModale({ nature: "levee", portage: portage.id, agent })} />
          {modale?.nature === "declaration" && <ModaleDeclarationPortage patient={id} parametres={parametres.data}
            onFermer={() => setModale(null)} />}
          {modale?.nature === "levee" && <ModaleLeveePortage patient={id} portage={modale.portage} agent={modale.agent}
            parametres={parametres.data} onFermer={() => setModale(null)} />}
        </>
      )}
    </section>
  );
}

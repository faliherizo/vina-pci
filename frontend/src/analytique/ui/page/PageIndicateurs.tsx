import { useState } from "react";
import { useTranslation } from "react-i18next";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { useIndicateurs, useParametresAnalytique } from "../../application/cas-utilisation/useLecturesAnalytique";
import type { Indicateur, ParametresAnalytique } from "../../domaine/modele/Analytique";
import { ModaleIndicateur } from "../modale/ModaleIndicateur";
import { ModaleRevisionIndicateur } from "../modale/ModaleRevisionIndicateur";
import { ModaleTranchesAge } from "../modale/ModaleTranchesAge";
import { TableauIndicateurs } from "../composant/TableauIndicateurs";

/** Liste des indicateurs, création et révision, une fois les valeurs proposées aux formules connues. */
function GestionIndicateurs({ parametres }: { readonly parametres: ParametresAnalytique }) {
  const { t } = useTranslation();
  const indicateurs = useIndicateurs();
  const [creation, setCreation] = useState(false);
  const [revise, setRevise] = useState<Indicateur | null>(null);
  const [tranches, setTranches] = useState(false);
  return (
    <>
      <div className="actions">
        <button type="button" onClick={() => { setCreation(true); }}>{t("analytique.indicateurs.nouveau")}</button>
        <button type="button" onClick={() => { setTranches(true); }}>{t("analytique.tranchesAge.ouvrir")}</button>
      </div>
      {indicateurs.isPending && <p role="status">{t("commun.chargement")}</p>}
      {indicateurs.isError && <AlerteErreur erreur={indicateurs.error} />}
      {indicateurs.data?.length === 0 && <p>{t("analytique.indicateurs.aucun")}</p>}
      {indicateurs.data !== undefined && indicateurs.data.length > 0
        && <TableauIndicateurs indicateurs={indicateurs.data} parametres={parametres} onReviser={setRevise} />}
      {creation && <ModaleIndicateur parametres={parametres} onFermer={() => { setCreation(false); }} />}
      {tranches && <ModaleTranchesAge onFermer={() => { setTranches(false); }} />}
      {revise !== null && <ModaleRevisionIndicateur indicateur={revise} parametres={parametres} onFermer={() => { setRevise(null); }} />}
    </>
  );
}

/** Indicateurs du tenant (ST-08, règles 1 et 5) : formules paramétrées, versionnées à chaque révision (CA-5). */
export function PageIndicateurs() {
  const { t } = useTranslation();
  const parametres = useParametresAnalytique();
  return (
    <main>
      <h1>{t("analytique.indicateurs.titre")}</h1>
      <p>{t("analytique.indicateurs.explication")}</p>
      {parametres.isPending && <p role="status">{t("commun.chargement")}</p>}
      {parametres.isError && <AlerteErreur erreur={parametres.error} />}
      {parametres.data !== undefined && <GestionIndicateurs parametres={parametres.data} />}
    </main>
  );
}

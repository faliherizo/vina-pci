import { useState } from "react";
import { useTranslation } from "react-i18next";
import { libelleTraduit } from "../../../commun/domaine/regle/libelleTraduit";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { useParametresExposition } from "../../application/cas-utilisation/useLecturesExposition";
import type { ParametresExposition } from "../../domaine/modele/Exposition";
import { libelleValeur } from "../../domaine/regle/libelleValeur";
import { ModaleCatalogueExposition } from "../modale/ModaleCatalogueExposition";
import { ModaleDenombrements } from "../modale/ModaleDenombrements";

function Designation({ parametres }: { readonly parametres: ParametresExposition }) {
  const { t, i18n } = useTranslation();
  const catalogue = parametres.catalogues.find((candidat) => candidat.id === parametres.catalogueTypesId);
  return (
    <dl>
      <div><dt>{t("exposition.parametres.catalogue")}</dt>
        <dd>{catalogue === undefined ? t("exposition.aucun") : `${catalogue.code} — ${libelleTraduit(catalogue.libelles, i18n.language, catalogue.code)}`}</dd></div>
      {parametres.denombrements.map((denombrement) => (
        <div key={denombrement.typeId}><dt>{libelleValeur(parametres.types, denombrement.typeId, i18n.language)}</dt>
          <dd>{t(`exposition.mode.${denombrement.mode}`)}</dd></div>
      ))}
    </dl>
  );
}

/** Paramètres des expositions (ST-03 bis, règle 3) : catalogue des types désigné et mode de dénombrement de chaque type. */
export function PageParametresExposition() {
  const { t } = useTranslation();
  const parametres = useParametresExposition();
  const [modale, setModale] = useState<"catalogue" | "denombrements" | null>(null);
  return (
    <main>
      <h1>{t("exposition.parametres.titre")}</h1>
      <p>{t("exposition.parametres.explication")}</p>
      {parametres.isPending && <p role="status">{t("commun.chargement")}</p>}
      {parametres.isError && <AlerteErreur erreur={parametres.error} />}
      {parametres.data !== undefined && (
        <>
          <Designation parametres={parametres.data} />
          <div className="actions">
            <button type="button" onClick={() => setModale("catalogue")}>{t("exposition.parametres.modifierCatalogue")}</button>
            <button type="button" onClick={() => setModale("denombrements")}>{t("exposition.parametres.modifierModes")}</button>
          </div>
          {modale === "catalogue" && <ModaleCatalogueExposition parametres={parametres.data} onFermer={() => setModale(null)} />}
          {modale === "denombrements" && <ModaleDenombrements parametres={parametres.data} onFermer={() => setModale(null)} />}
        </>
      )}
    </main>
  );
}

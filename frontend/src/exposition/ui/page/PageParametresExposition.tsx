import { useState } from "react";
import { useTranslation } from "react-i18next";
import { libelleTraduit } from "../../../commun/domaine/regle/libelleTraduit";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { useParametresExposition } from "../../application/cas-utilisation/useLecturesExposition";
import type { ParametresExposition } from "../../domaine/modele/Exposition";
import { libelleValeur } from "../../domaine/regle/libelleValeur";
import { ModaleCatalogueChirurgiens } from "../modale/ModaleCatalogueChirurgiens";
import { ModaleCatalogueExposition } from "../modale/ModaleCatalogueExposition";
import { ModaleDenombrements } from "../modale/ModaleDenombrements";

type Modale = "catalogue" | "denombrements" | "chirurgiens";

/** « CODE — libellé » du catalogue désigné, « Aucun » sinon. */
function useLibelleCatalogue(parametres: ParametresExposition): (id: string | null) => string {
  const { t, i18n } = useTranslation();
  return (id) => {
    const catalogue = parametres.catalogues.find((candidat) => candidat.id === id);
    return catalogue === undefined ? t("exposition.aucun") : `${catalogue.code} — ${libelleTraduit(catalogue.libelles, i18n.language, catalogue.code)}`;
  };
}

function Designation({ parametres }: { readonly parametres: ParametresExposition }) {
  const { t, i18n } = useTranslation();
  const libelleCatalogue = useLibelleCatalogue(parametres);
  return (
    <dl>
      <div><dt>{t("exposition.parametres.catalogue")}</dt><dd>{libelleCatalogue(parametres.catalogueTypesId)}</dd></div>
      {parametres.denombrements.map((denombrement) => (
        <div key={denombrement.typeId}><dt>{libelleValeur(parametres.types, denombrement.typeId, i18n.language)}</dt>
          <dd>{t(`exposition.mode.${denombrement.mode}`)}</dd></div>
      ))}
      <div><dt>{t("exposition.parametres.catalogueChirurgiens")}</dt><dd>{libelleCatalogue(parametres.catalogueChirurgiensId)}</dd></div>
    </dl>
  );
}

function ModaleOuverte({ modale, parametres, onFermer }: { readonly modale: Modale; readonly parametres: ParametresExposition; readonly onFermer: () => void }) {
  if (modale === "catalogue") return <ModaleCatalogueExposition parametres={parametres} onFermer={onFermer} />;
  if (modale === "denombrements") return <ModaleDenombrements parametres={parametres} onFermer={onFermer} />;
  return <ModaleCatalogueChirurgiens parametres={parametres} onFermer={onFermer} />;
}

/**
 * Paramètres des expositions (ST-03 bis, règle 3) : catalogue des types désigné et mode de dénombrement de chaque type ; catalogue des
 * chirurgiens désigné dans le référentiel (ST-37).
 */
export function PageParametresExposition() {
  const { t } = useTranslation();
  const parametres = useParametresExposition();
  const [modale, setModale] = useState<Modale | null>(null);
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
            <button type="button" onClick={() => setModale("chirurgiens")}>{t("exposition.parametres.modifierChirurgiens")}</button>
          </div>
          {modale !== null && <ModaleOuverte modale={modale} parametres={parametres.data} onFermer={() => setModale(null)} />}
        </>
      )}
    </main>
  );
}

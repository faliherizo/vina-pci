import { useState } from "react";
import { useTranslation } from "react-i18next";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { useCatalogues } from "../../application/cas-utilisation/useCatalogues";
import type { Catalogue, ValeurCatalogue } from "../../domaine/modele/Catalogue";
import { TableauCatalogues } from "../composant/TableauCatalogues";
import { ModaleCorrespondances } from "../modale/ModaleCorrespondances";
import { ModaleNouveauCatalogue } from "../modale/ModaleNouveauCatalogue";
import { ModaleRetraitValeur } from "../modale/ModaleRetraitValeur";
import { ModaleValeurs } from "../modale/ModaleValeurs";

type Modale =
  | { readonly nature: "creation" }
  | { readonly nature: "valeurs"; readonly catalogue: Catalogue }
  | { readonly nature: "retrait"; readonly catalogue: Catalogue; readonly valeur: ValeurCatalogue }
  | { readonly nature: "correspondances"; readonly catalogue: Catalogue };

interface ProprietesModale {
  readonly modale: Modale;
  readonly onOuvrir: (modale: Modale | null) => void;
}

/** Une seule modale montée à la fois ; le retrait revient ensuite aux valeurs du même catalogue. */
function ModaleCourante({ modale, onOuvrir }: ProprietesModale) {
  const fermer = () => onOuvrir(null);
  switch (modale.nature) {
    case "creation":
      return <ModaleNouveauCatalogue onFermer={fermer} />;
    case "valeurs":
      return <ModaleValeurs catalogue={modale.catalogue} onFermer={fermer}
        onRetirer={(valeur) => onOuvrir({ nature: "retrait", catalogue: modale.catalogue, valeur })} />;
    case "retrait":
      return <ModaleRetraitValeur catalogue={modale.catalogue} valeur={modale.valeur}
        onFermer={() => onOuvrir({ nature: "valeurs", catalogue: modale.catalogue })} />;
    case "correspondances":
      return <ModaleCorrespondances catalogue={modale.catalogue} onFermer={fermer} />;
  }
}

/** États de la liste : chargement, erreur annoncée, liste vide, catalogues. */
function ListeCatalogues({ onOuvrir }: Pick<ProprietesModale, "onOuvrir">) {
  const { t } = useTranslation();
  const catalogues = useCatalogues();
  if (catalogues.isPending) return <p role="status">{t("commun.chargement")}</p>;
  if (catalogues.isError) return <AlerteErreur erreur={catalogues.error} />;
  if (catalogues.data.length === 0) return <p>{t("referentiel.catalogues.aucun")}</p>;
  return (
    <TableauCatalogues catalogues={catalogues.data}
      onValeurs={(catalogue) => onOuvrir({ nature: "valeurs", catalogue })}
      onCorrespondances={(catalogue) => onOuvrir({ nature: "correspondances", catalogue })} />
  );
}

/** Console d'administration du tenant : catalogues, valeurs et correspondances de codes (MT-04, UI-34). */
export function PageCatalogues() {
  const { t } = useTranslation();
  const [modale, setModale] = useState<Modale | null>(null);
  return (
    <main>
      <h1>{t("referentiel.catalogues.titre")}</h1>
      <button type="button" onClick={() => setModale({ nature: "creation" })}>{t("referentiel.catalogues.nouveau")}</button>
      <ListeCatalogues onOuvrir={setModale} />
      {modale !== null && <ModaleCourante modale={modale} onOuvrir={setModale} />}
    </main>
  );
}

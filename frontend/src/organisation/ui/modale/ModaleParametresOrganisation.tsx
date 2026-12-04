import type { SyntheticEvent } from "react";
import { useTranslation } from "react-i18next";
import { libelleTraduit } from "../../../commun/domaine/regle/libelleTraduit";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { valeurDuChamp } from "../../../commun/ui/composant/ChampFormulaire";
import { ChampSelection, type OptionSelection } from "../../../commun/ui/composant/ChampSelection";
import { ModaleDialogue } from "../../../commun/ui/composant/ModaleDialogue";
import { useDesignerCatalogueClienteles } from "../../application/cas-utilisation/useCommandesClienteles";
import { useDesignerCatalogueTypes } from "../../application/cas-utilisation/useDesignerCatalogueTypes";
import { useParametresOrganisation } from "../../application/cas-utilisation/useParametresOrganisation";
import type { ParametresOrganisation } from "../../domaine/modele/Installation";

interface Proprietes {
  readonly onFermer: () => void;
}

interface ProprietesFormulaire {
  readonly parametres: ParametresOrganisation;
  readonly options: readonly OptionSelection[];
  readonly onFermer: () => void;
}

/** Catalogue des types d'installation (MT-04, CA-7). */
function FormulaireTypes({ parametres, options, onFermer }: ProprietesFormulaire) {
  const { t } = useTranslation();
  const designation = useDesignerCatalogueTypes();
  const soumettre = (evenement: SyntheticEvent<HTMLFormElement>) => {
    evenement.preventDefault();
    designation.mutate(valeurDuChamp(new FormData(evenement.currentTarget), "catalogueTypesInstallationId"), { onSuccess: onFermer });
  };
  return (
    <form onSubmit={soumettre} noValidate>
      {designation.isError && <AlerteErreur erreur={designation.error} />}
      <ChampSelection libelle={t("organisation.parametres.catalogue")} nom="catalogueTypesInstallationId" options={options}
        optionVide={t("organisation.parametres.aucun")} valeurInitiale={parametres.catalogueTypesInstallationId ?? ""}
        erreur={designation.error} />
      <button type="submit" disabled={designation.isPending}>{t("organisation.parametres.enregistrer")}</button>
    </form>
  );
}

/** Catalogue des clientèles attribuées aux unités (ST-36 b) : ventilation des taux par clientèle. */
function FormulaireClienteles({ parametres, options, onFermer }: ProprietesFormulaire) {
  const { t } = useTranslation();
  const designation = useDesignerCatalogueClienteles();
  const soumettre = (evenement: SyntheticEvent<HTMLFormElement>) => {
    evenement.preventDefault();
    designation.mutate(valeurDuChamp(new FormData(evenement.currentTarget), "catalogueClientelesId"), { onSuccess: onFermer });
  };
  return (
    <form onSubmit={soumettre} noValidate>
      {designation.isError && <AlerteErreur erreur={designation.error} />}
      <ChampSelection libelle={t("organisation.parametres.catalogueClienteles")} nom="catalogueClientelesId" options={options}
        optionVide={t("organisation.parametres.aucuneClientele")} valeurInitiale={parametres.catalogueClientelesId ?? ""}
        erreur={designation.error} />
      <button type="submit" disabled={designation.isPending}>{t("organisation.parametres.enregistrerClienteles")}</button>
    </form>
  );
}

/** Le tenant désigne lesquels de ses catalogues fournissent les types d'installation (MT-04) et les clientèles (ST-36 b). */
export function ModaleParametresOrganisation({ onFermer }: Proprietes) {
  const { t, i18n } = useTranslation();
  const parametres = useParametresOrganisation();
  const options = (parametres.data?.catalogues ?? []).map((catalogue) => ({
    valeur: catalogue.id, libelle: `${catalogue.code} — ${libelleTraduit(catalogue.libelles, i18n.language, catalogue.code)}`,
  }));
  return (
    <ModaleDialogue titre={t("organisation.parametres.titre")} onFermer={onFermer}>
      <p>{t("organisation.parametres.explication")}</p>
      {parametres.isPending && <p role="status">{t("commun.chargement")}</p>}
      {parametres.isError && <AlerteErreur erreur={parametres.error} />}
      {parametres.data !== undefined && (
        <>
          <FormulaireTypes parametres={parametres.data} options={options} onFermer={onFermer} />
          <FormulaireClienteles parametres={parametres.data} options={options} onFermer={onFermer} />
        </>
      )}
    </ModaleDialogue>
  );
}

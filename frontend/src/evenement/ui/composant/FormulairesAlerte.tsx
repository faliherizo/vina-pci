import type { SyntheticEvent } from "react";
import { useTranslation } from "react-i18next";
import { ErreurApi } from "../../../commun/domaine/erreur/ErreursApi";
import { libelleTraduit } from "../../../commun/domaine/regle/libelleTraduit";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { useDesignerAlertes } from "../../application/cas-utilisation/useEvenements";
import type { FormulaireAlerte } from "../../domaine/modele/Evenement";

/** Formulaires publiés à cocher (ST-23, règles 1 et 2), enregistrés ensemble : la désignation remplace la précédente. */
export function FormulairesAlerte({ formulaires }: { readonly formulaires: readonly FormulaireAlerte[] }) {
  const { t, i18n } = useTranslation();
  const designer = useDesignerAlertes();
  const erreurs = designer.error instanceof ErreurApi ? designer.error.erreurs : [];
  const enregistrer = (evenement: SyntheticEvent<HTMLFormElement>) => {
    evenement.preventDefault();
    designer.mutate(new FormData(evenement.currentTarget).getAll("formulaires").map(String));
  };
  return (
    <form aria-label={t("evenement.alertes.titre")} onSubmit={enregistrer} noValidate>
      {designer.isError && <AlerteErreur erreur={designer.error} />}
      {erreurs.length > 0 && <ul id="erreurs-alertes">{erreurs.map((erreur) => <li key={erreur.code}>{t(`commun.erreur.${erreur.code}`)}</li>)}</ul>}
      <fieldset aria-describedby={erreurs.length > 0 ? "erreurs-alertes" : undefined}>
        <legend>{t("evenement.alertes.formulaires")}</legend>
        {formulaires.map((formulaire) => (
          <label key={formulaire.id} className="case">
            <input type="checkbox" name="formulaires" value={formulaire.id} defaultChecked={formulaire.designe} />
            {`${formulaire.code} — ${libelleTraduit(formulaire.libelles, i18n.language, formulaire.code)}`}
          </label>
        ))}
      </fieldset>
      <button type="submit" className="principal" disabled={designer.isPending}>{t("evenement.alertes.enregistrer")}</button>
      {designer.isSuccess && <p role="status">{t("evenement.alertes.enregistrees")}</p>}
    </form>
  );
}

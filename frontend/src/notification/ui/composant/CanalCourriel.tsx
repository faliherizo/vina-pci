import { useId, type SyntheticEvent } from "react";
import { useTranslation } from "react-i18next";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { ErreurApi } from "../../../commun/domaine/erreur/ErreursApi";
import { useCourrielActif, useDefinirCourrielActif } from "../../application/cas-utilisation/useNotifications";

/**
 * Canal courriel du tenant (ST-32, R-5) : désactivé, seuls les avis dans l'application sont émis. Un refus (403) n'est pas répété
 * ici : la page l'annonce déjà pour les destinataires, soumis à la même permission.
 */
export function CanalCourriel() {
  const courriel = useCourrielActif();
  if (courriel.isError && !(courriel.error instanceof ErreurApi && courriel.error.statut === 403)) {
    return <AlerteErreur erreur={courriel.error} />;
  }
  return courriel.data === undefined ? null : <FormulaireCanal estActif={courriel.data} />;
}

function FormulaireCanal({ estActif }: { readonly estActif: boolean }) {
  const { t } = useTranslation();
  const champ = useId();
  const definir = useDefinirCourrielActif();
  const enregistrer = (evenement: SyntheticEvent<HTMLFormElement>) => {
    evenement.preventDefault();
    definir.mutate(new FormData(evenement.currentTarget).get("courrielActif") === "oui");
  };
  return (
    <section aria-labelledby="titre-canal">
      <h2 id="titre-canal">{t("notification.canal.titre")}</h2>
      <p>{t("notification.canal.explication")}</p>
      {definir.isError && <AlerteErreur erreur={definir.error} />}
      <form aria-labelledby="titre-canal" onSubmit={enregistrer}>
        <p className="case">
          <input type="checkbox" id={champ} name="courrielActif" value="oui" defaultChecked={estActif} />
          <label htmlFor={champ}>{t("notification.canal.courriel")}</label>
        </p>
        <button type="submit" disabled={definir.isPending}>{t("notification.canal.enregistrer")}</button>
      </form>
      {definir.isSuccess && <p role="status">{t("notification.canal.enregistre")}</p>}
    </section>
  );
}

import type { SyntheticEvent } from "react";
import { useTranslation } from "react-i18next";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { valeurDuChamp } from "../../../commun/ui/composant/ChampFormulaire";
import { useDefinirDurees } from "../../application/cas-utilisation/useRetention";
import { dureesSaisies, type DureesRetention } from "../../domaine/modele/Retention";
import { ChampDuree } from "./ChampDuree";

interface Proprietes {
  readonly fixees: DureesRetention;
}

/** Durées de conservation par catégorie (MT-08 b, règle 1), enregistrées ensemble ; un champ vide retire la durée. */
export function DureesConservation({ fixees }: Proprietes) {
  const { t } = useTranslation();
  const definir = useDefinirDurees();
  const enregistrer = (evenement: SyntheticEvent<HTMLFormElement>) => {
    evenement.preventDefault();
    const formulaire = new FormData(evenement.currentTarget);
    definir.mutate(dureesSaisies(Object.fromEntries(fixees.categories.map((categorie) => [categorie.nom,
      valeurDuChamp(formulaire, categorie.nom)]))));
  };
  return (
    <section aria-labelledby="titre-durees">
      <h2 id="titre-durees">{t("retention.durees")}</h2>
      <p>{t("retention.sansDuree")}</p>
      {definir.isError && <AlerteErreur erreur={definir.error} />}
      <form aria-labelledby="titre-durees" onSubmit={enregistrer} noValidate>
        {fixees.categories.map((categorie) => (
          <ChampDuree key={categorie.nom} categorie={categorie} jours={fixees.durees[categorie.nom]} erreur={definir.error} />
        ))}
        <button type="submit" className="principal" disabled={definir.isPending}>{t("retention.enregistrer")}</button>
      </form>
      {definir.isSuccess && <p role="status">{t("retention.enregistrees")}</p>}
    </section>
  );
}

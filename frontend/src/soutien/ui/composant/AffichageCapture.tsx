import { useTranslation } from "react-i18next";
import type { UseQueryResult } from "@tanstack/react-query";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";

interface Proprietes {
  /** Lecture de la capture, lancée par le parent quand `estDemandee` passe à vrai. */
  readonly capture: UseQueryResult<string>;
  readonly estDemandee: boolean;
  readonly onDemander: () => void;
  /** Avertissement affiché avant l'affichage (consignation des lectures de l'éditeur). */
  readonly avertissement: string;
}

/** Capture chargée seulement à la demande (ADR 0060), affichée en image avec un texte de remplacement. */
export function AffichageCapture({ capture, estDemandee, onDemander, avertissement }: Proprietes) {
  const { t } = useTranslation();
  return (
    <section aria-labelledby="titre-capture">
      <h2 id="titre-capture">{t("soutien.capture.titre")}</h2>
      <p>{avertissement}</p>
      {!estDemandee && <button type="button" onClick={onDemander}>{t("soutien.capture.afficher")}</button>}
      {estDemandee && capture.isPending && <p role="status">{t("commun.chargement")}</p>}
      {capture.isError && <AlerteErreur erreur={capture.error} />}
      {capture.data !== undefined && <img className="capture-billet" src={capture.data} alt={t("soutien.capture.alt")} />}
    </section>
  );
}

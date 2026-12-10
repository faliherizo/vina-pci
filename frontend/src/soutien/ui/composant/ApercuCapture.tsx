import { useTranslation } from "react-i18next";
import { ErreurApi } from "../../../commun/domaine/erreur/ErreursApi";
import type { Capture } from "../../domaine/modele/Billet";
import { CaseACocher } from "./CaseACocher";

interface Proprietes {
  readonly capture: Capture | null;
  readonly estJointe: boolean;
  readonly onBasculer: (estJointe: boolean) => void;
  readonly erreur: unknown;
}

/** Aperçu de la capture avant l'envoi (ADR 0060) : l'utilisateur voit ce qui part et peut la retirer. */
export function ApercuCapture({ capture, estJointe, onBasculer, erreur }: Proprietes) {
  const { t } = useTranslation();
  if (capture === null) return <p>{t("soutien.signalement.captureIndisponible")}</p>;
  const code = erreur instanceof ErreurApi ? erreur.erreurDuChamp("capture") : undefined;
  return (
    <figure className="apercu-capture">
      {estJointe && <img src={`data:${capture.type};base64,${capture.base64}`} alt={t("soutien.signalement.altCapture")} />}
      <figcaption>{t("soutien.signalement.legendeCapture")}</figcaption>
      <CaseACocher libelle={t("soutien.champs.joindreCapture")} nom="joindreCapture" erreur={null} estCochee={estJointe} onBasculer={onBasculer} />
      {code !== undefined && <p className="erreur-champ">{t(`commun.erreur.${code}`)}</p>}
    </figure>
  );
}

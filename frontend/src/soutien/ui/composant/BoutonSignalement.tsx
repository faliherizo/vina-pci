import { useState } from "react";
import { useTranslation } from "react-i18next";
import { Link, useLocation } from "react-router";
import { ModaleDialogue } from "../../../commun/ui/composant/ModaleDialogue";
import { useCaptureEcran } from "../../application/cas-utilisation/useCaptureEcran";
import type { Capture } from "../../domaine/modele/Billet";
import { FormulaireSignalement } from "./FormulaireSignalement";

type Etat =
  | { readonly etape: "ferme" }
  | { readonly etape: "capture" }
  | { readonly etape: "saisie"; readonly capture: Capture | null; readonly ecran: string }
  | { readonly etape: "envoye"; readonly id: string };

/**
 * « Signaler un problème » du bandeau (ST-68, CA-7) : l'écran est capturé AVANT l'ouverture de la modale, pour que la capture montre
 * ce que voyait l'utilisateur ; une capture impossible n'empêche pas le signalement.
 */
export function BoutonSignalement() {
  const { t } = useTranslation();
  const capture = useCaptureEcran();
  const { pathname } = useLocation();
  const [etat, setEtat] = useState<Etat>({ etape: "ferme" });
  const fermer = () => { setEtat({ etape: "ferme" }); };
  const ouvrir = () => {
    setEtat({ etape: "capture" });
    void capture.capturer().then((prise) => { setEtat({ etape: "saisie", capture: prise, ecran: pathname }); },
      () => { setEtat({ etape: "saisie", capture: null, ecran: pathname }); });
  };
  return (
    <>
      <button type="button" className="bouton-signalement" disabled={etat.etape === "capture"} onClick={ouvrir}>
        {t(etat.etape === "capture" ? "soutien.signalement.captureEnCours" : "soutien.signalement.bouton")}
      </button>
      {etat.etape === "saisie" && (
        <ModaleDialogue titre={t("soutien.signalement.titre")} onFermer={fermer}>
          <FormulaireSignalement capture={etat.capture} ecran={etat.ecran} onEnvoye={(id) => { setEtat({ etape: "envoye", id }); }} />
        </ModaleDialogue>
      )}
      {etat.etape === "envoye" && (
        <ModaleDialogue titre={t("soutien.signalement.titre")} onFermer={fermer}>
          <p role="status">{t("soutien.signalement.envoye")}</p>
          <p><Link to={`/soutien/billets/${encodeURIComponent(etat.id)}`} onClick={fermer}>{t("soutien.signalement.voirBillet")}</Link></p>
        </ModaleDialogue>
      )}
    </>
  );
}

import type { SyntheticEvent } from "react";
import { useTranslation } from "react-i18next";
import { valeurDuChamp } from "../../../commun/ui/composant/ChampFormulaire";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { ModaleDialogue } from "../../../commun/ui/composant/ModaleDialogue";
import type { Priorite } from "../../domaine/modele/Billet";
import { prioriteSaisie } from "../../domaine/regle/priorites";
import { ChoixPriorite } from "../composant/ChoixPriorite";

interface Proprietes {
  readonly actuelle: Priorite;
  readonly erreur: unknown;
  readonly enCours: boolean;
  readonly onReclasser: (priorite: Priorite) => void;
  readonly onFermer: () => void;
}

/** Reclassement confirmé en modale (ST-68, CA-5) : le serveur recalcule les échéances de la nouvelle priorité. */
export function ModaleReclassement({ actuelle, erreur, enCours, onReclasser, onFermer }: Proprietes) {
  const { t } = useTranslation();
  const soumettre = (evenement: SyntheticEvent<HTMLFormElement>) => {
    evenement.preventDefault();
    onReclasser(prioriteSaisie(valeurDuChamp(new FormData(evenement.currentTarget), "priorite")) ?? actuelle);
  };
  return (
    <ModaleDialogue titre={t("soutien.reclassement.titre")} onFermer={onFermer}>
      <p>{t("soutien.reclassement.explication")}</p>
      {erreur !== null && <AlerteErreur erreur={erreur} />}
      <form onSubmit={soumettre} noValidate>
        <ChoixPriorite nom="priorite" erreur={erreur} valeurInitiale={actuelle} />
        <button type="submit" disabled={enCours}>{t("soutien.reclassement.action")}</button>
      </form>
    </ModaleDialogue>
  );
}

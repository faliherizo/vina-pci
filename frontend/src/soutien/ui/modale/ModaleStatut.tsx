import { useTranslation } from "react-i18next";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { ModaleDialogue } from "../../../commun/ui/composant/ModaleDialogue";
import type { StatutFinal } from "../../domaine/modele/Billet";

interface Proprietes {
  readonly statut: StatutFinal;
  readonly erreur: unknown;
  readonly enCours: boolean;
  readonly onConfirmer: () => void;
  readonly onFermer: () => void;
}

/** Passage à « résolu » ou « fermé » confirmé en modale ; une transition interdite revient en 409 `soutien.transition-invalide`. */
export function ModaleStatut({ statut, erreur, enCours, onConfirmer, onFermer }: Proprietes) {
  const { t } = useTranslation();
  return (
    <ModaleDialogue titre={t(`soutien.changementStatut.${statut}.titre`)} onFermer={onFermer}>
      <p>{t(`soutien.changementStatut.${statut}.message`)}</p>
      {erreur !== null && <AlerteErreur erreur={erreur} />}
      <div className="actions">
        <button type="button" className="principal" disabled={enCours} onClick={onConfirmer}>{t(`soutien.changementStatut.${statut}.action`)}</button>
        <button type="button" onClick={onFermer}>{t("commun.annuler")}</button>
      </div>
    </ModaleDialogue>
  );
}

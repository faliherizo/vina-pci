import { useState, type SyntheticEvent } from "react";
import { useTranslation } from "react-i18next";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { ChampFormulaire, valeurDuChamp } from "../../../commun/ui/composant/ChampFormulaire";
import { ModaleDialogue } from "../../../commun/ui/composant/ModaleDialogue";
import { useDefinirTranchesAge } from "../../application/cas-utilisation/useCommandesAnalytique";
import { useTranchesAge } from "../../application/cas-utilisation/useLecturesAnalytique";
import { lireBornes } from "../../domaine/regle/libelleAnalytique";

interface Proprietes {
  readonly onFermer: () => void;
}

/** Saisie des âges de début ; une saisie non numérique est signalée sans appel, le reste est contrôlé par l'API (champ `bornes`). */
function FormulaireTranches({ bornes, onFermer }: { readonly bornes: readonly number[]; readonly onFermer: () => void }) {
  const { t } = useTranslation();
  const definition = useDefinirTranchesAge();
  const [saisieInvalide, setSaisieInvalide] = useState(false);
  const soumettre = (evenement: SyntheticEvent<HTMLFormElement>) => {
    evenement.preventDefault();
    const lues = lireBornes(valeurDuChamp(new FormData(evenement.currentTarget), "bornes"));
    setSaisieInvalide(lues === null);
    if (lues !== null) definition.mutate(lues, { onSuccess: onFermer });
  };
  return (
    <form onSubmit={soumettre} noValidate aria-label={t("analytique.tranchesAge.titre")}>
      {saisieInvalide && <p role="alert" className="erreur">{t("analytique.tranchesAge.saisieInvalide")}</p>}
      {definition.isError && <AlerteErreur erreur={definition.error} />}
      <ChampFormulaire libelle={t("analytique.tranchesAge.bornes")} nom="bornes" aide={t("analytique.tranchesAge.aide")}
        erreur={definition.error} valeurInitiale={bornes.join(", ")} />
      <button type="submit" disabled={definition.isPending}>{t("analytique.tranchesAge.enregistrer")}</button>
    </form>
  );
}

/** Tranches d'âge du tenant (ST-36 b, C-68) : aucune borne n'est figée, la ventilation par tranche d'âge les exige. */
export function ModaleTranchesAge({ onFermer }: Proprietes) {
  const { t } = useTranslation();
  const tranches = useTranchesAge();
  return (
    <ModaleDialogue titre={t("analytique.tranchesAge.titre")} onFermer={onFermer}>
      <p>{t("analytique.tranchesAge.explication")}</p>
      {tranches.isPending && <p role="status">{t("commun.chargement")}</p>}
      {tranches.isError && <AlerteErreur erreur={tranches.error} />}
      {tranches.data !== undefined && <FormulaireTranches bornes={tranches.data} onFermer={onFermer} />}
    </ModaleDialogue>
  );
}

import type { SyntheticEvent } from "react";
import { useTranslation } from "react-i18next";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { valeurDuChamp } from "../../../commun/ui/composant/ChampFormulaire";
import { ChampSelection } from "../../../commun/ui/composant/ChampSelection";
import { ModaleDialogue } from "../../../commun/ui/composant/ModaleDialogue";
import { useLeverPrecaution } from "../../application/cas-utilisation/useCommandesPrecaution";
import type { ParametresPrecaution } from "../../domaine/modele/Precaution";
import { libelleValeur } from "../../domaine/regle/libelleValeur";
import { ChampMoment } from "../composant/ChampMoment";

interface Proprietes {
  readonly patient: string;
  readonly precaution: string;
  readonly libelle: string;
  readonly parametres: ParametresPrecaution;
  readonly onFermer: () => void;
}

/** Levée d'une précaution (ST-04, CA-2) : fin et motif de levée exigés ; une précaution levée l'est définitivement. */
export function ModaleLeveePrecaution({ patient, precaution, libelle, parametres, onFermer }: Proprietes) {
  const { t, i18n } = useTranslation();
  const levee = useLeverPrecaution(patient, precaution);
  const motifs = parametres.motifsLevee;
  const soumettre = (evenement: SyntheticEvent<HTMLFormElement>) => {
    evenement.preventDefault();
    const donnees = new FormData(evenement.currentTarget);
    levee.mutate({ fin: valeurDuChamp(donnees, "fin"), motifLevee: valeurDuChamp(donnees, "motifLevee") }, { onSuccess: onFermer });
  };
  return (
    <ModaleDialogue titre={t("precaution.levee.titre", { precaution: libelle })} onFermer={onFermer}>
      {levee.isError && <AlerteErreur erreur={levee.error} />}
      <form onSubmit={soumettre} noValidate>
        <ChampMoment libelle={t("precaution.champ.fin")} nom="fin" erreur={levee.error} />
        <ChampSelection libelle={t("precaution.champ.motifLevee")} nom="motifLevee" optionVide={t("precaution.choisir")}
          options={motifs.filter((motif) => motif.estEnVigueur)
            .map((motif) => ({ valeur: motif.id, libelle: libelleValeur(motifs, motif.id, i18n.language) }))}
          erreur={levee.error} />
        <button type="submit" disabled={levee.isPending}>{t("precaution.levee.enregistrer")}</button>
      </form>
    </ModaleDialogue>
  );
}

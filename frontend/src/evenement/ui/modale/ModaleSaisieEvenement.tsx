import { useState, type SyntheticEvent } from "react";
import { useTranslation } from "react-i18next";
import { libelleTraduit } from "../../../commun/domaine/regle/libelleTraduit";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { ChampFormulaire, valeurDuChamp } from "../../../commun/ui/composant/ChampFormulaire";
import { ChampSelection } from "../../../commun/ui/composant/ChampSelection";
import { ModaleDialogue } from "../../../commun/ui/composant/ModaleDialogue";
import { useSaisirEvenement } from "../../application/cas-utilisation/useEvenements";
import type { FormulaireSaisie, InstallationEvenement } from "../../domaine/modele/Evenement";
import { ChampEvenement } from "../composant/ChampEvenement";

interface Proprietes {
  readonly patient: string;
  readonly formulaires: readonly FormulaireSaisie[];
  readonly installations: readonly InstallationEvenement[];
  readonly onFermer: () => void;
}

/** Saisie d'un événement (UI-18, MT-06 b) : formulaire publié choisi, puis ses champs ; tout est contrôlé par le serveur. */
export function ModaleSaisieEvenement({ patient, formulaires, installations, onFermer }: Proprietes) {
  const { t, i18n } = useTranslation();
  const saisie = useSaisirEvenement(patient);
  const [choisi, setChoisi] = useState<FormulaireSaisie | undefined>(undefined);
  const soumettre = (evenement: SyntheticEvent<HTMLFormElement>) => {
    evenement.preventDefault();
    const donnees = new FormData(evenement.currentTarget);
    saisie.mutate({ formulaireId: choisi?.id ?? "", installationId: valeurDuChamp(donnees, "installationId"),
      moment: valeurDuChamp(donnees, "moment"), valeurs: Object.fromEntries((choisi?.champs ?? [])
        .map((champ) => [champ.code, valeurDuChamp(donnees, `valeurs.${champ.code}`)])) }, { onSuccess: onFermer });
  };
  return (
    <ModaleDialogue titre={t("evenement.saisir")} onFermer={onFermer}>
      {saisie.isError && <AlerteErreur erreur={saisie.error} />}
      <form onSubmit={soumettre} noValidate>
        <div className="champ">
          <label htmlFor="formulaire-evenement">{t("evenement.formulaire")}</label>
          <select id="formulaire-evenement" value={choisi?.id ?? ""} onChange={(e) => { setChoisi(formulaires.find((f) => f.id === e.target.value)); }}>
            <option value="">{t("evenement.choisir")}</option>
            {formulaires.map((f) => <option key={f.id} value={f.id}>{libelleTraduit(f.libelles, i18n.language, f.code)}</option>)}
          </select>
        </div>
        <ChampSelection libelle={t("evenement.installation")} nom="installationId" optionVide={t("evenement.choisir")} erreur={saisie.error}
          options={installations.map((installation) => ({ valeur: installation.id, libelle: `${installation.code} — ${installation.nom}` }))} />
        <ChampFormulaire libelle={t("evenement.moment")} nom="moment" type="datetime-local" erreur={saisie.error} />
        {choisi?.champs.map((champ) => <ChampEvenement key={champ.code} champ={champ} erreur={saisie.error} />)}
        <button type="submit" disabled={saisie.isPending}>{t("evenement.enregistrer")}</button>
      </form>
    </ModaleDialogue>
  );
}

import { useTranslation } from "react-i18next";
import { ChampFormulaire, valeurDuChamp } from "../../../commun/ui/composant/ChampFormulaire";
import { ChampSelection } from "../../../commun/ui/composant/ChampSelection";
import type { InstallationCas, ParametresSurveillance, SaisieCas } from "../../domaine/modele/Surveillance";
import { libelleValeur } from "../../domaine/regle/workflow";

interface Proprietes {
  readonly parametres: ParametresSurveillance;
  readonly installations: readonly InstallationCas[];
  readonly erreur: unknown;
  readonly initiale?: SaisieCas;
}

/** Saisie lue d'un formulaire de cas. */
export function saisieDuFormulaire(formulaire: HTMLFormElement): SaisieCas {
  const donnees = new FormData(formulaire);
  return { programmeId: valeurDuChamp(donnees, "programmeId"), installationId: valeurDuChamp(donnees, "installationId"),
    debut: valeurDuChamp(donnees, "debut") };
}

/** Programme (valeurs en vigueur du catalogue désigné), installation active et date de début d'un cas (ST-02, règle 7). */
export function ChampsCas({ parametres, installations, erreur, initiale }: Proprietes) {
  const { t, i18n } = useTranslation();
  return (
    <>
      <ChampSelection libelle={t("surveillance.cas.champ.programme")} nom="programmeId" optionVide={t("surveillance.choisir")}
        options={parametres.programmes.filter((programme) => programme.estEnVigueur)
          .map((programme) => ({ valeur: programme.id, libelle: libelleValeur(parametres.programmes, programme.id, i18n.language) }))}
        valeurInitiale={initiale?.programmeId ?? ""} erreur={erreur} />
      <ChampSelection libelle={t("surveillance.cas.champ.installation")} nom="installationId" optionVide={t("surveillance.choisir")}
        options={installations.map((installation) => ({ valeur: installation.id, libelle: `${installation.code} — ${installation.nom}` }))}
        valeurInitiale={initiale?.installationId ?? ""} erreur={erreur} />
      <ChampFormulaire libelle={t("surveillance.cas.champ.debut")} nom="debut" type="date" valeurInitiale={initiale?.debut ?? ""}
        erreur={erreur} />
    </>
  );
}

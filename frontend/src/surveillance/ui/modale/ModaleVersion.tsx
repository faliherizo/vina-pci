import { useId, type SyntheticEvent } from "react";
import { useTranslation } from "react-i18next";
import { ErreurApi } from "../../../commun/domaine/erreur/ErreursApi";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { ChampFormulaire, valeurDuChamp } from "../../../commun/ui/composant/ChampFormulaire";
import { ModaleDialogue } from "../../../commun/ui/composant/ModaleDialogue";
import { useRediger } from "../../application/cas-utilisation/useCommandesSurveillance";
import type { Definition, ParametresSurveillance } from "../../domaine/modele/Surveillance";
import { composerCriteres } from "../../domaine/regle/criteres";
import { CasesValeurs } from "../composant/CasesValeurs";
import { ChampsExposition } from "../composant/ChampsExposition";

interface Proprietes {
  readonly definition: Definition;
  readonly parametres: ParametresSurveillance;
  readonly onFermer: () => void;
}

/** Rédaction du brouillon (ST-03, règle 6) : tous les critères renseignés doivent être satisfaits (ET). */
export function ModaleVersion({ definition, parametres, onFermer }: Proprietes) {
  const { t } = useTranslation();
  const id = useId();
  const redaction = useRediger(definition.id);
  const code = redaction.error instanceof ErreurApi ? redaction.error.erreurDuChamp("criteres") : undefined;
  const description = code === undefined ? undefined : `${id}-erreur`;
  const soumettre = (evenement: SyntheticEvent<HTMLFormElement>) => {
    evenement.preventDefault();
    const donnees = new FormData(evenement.currentTarget);
    const coches = (nom: string) => donnees.getAll(nom).filter((valeur): valeur is string => typeof valeur === "string");
    redaction.mutate(composerCriteres(coches("organismes"), coches("specimens"), valeurDuChamp(donnees, "heures"), {
      types: coches("expositions"), heures: valeurDuChamp(donnees, "heuresExposition"),
      heuresRetrait: valeurDuChamp(donnees, "heuresRetrait") }),
      { onSuccess: onFermer });
  };
  return (
    <ModaleDialogue titre={t("surveillance.version.titre", { code: definition.code })} onFermer={onFermer}>
      <p>{t("surveillance.version.explication")}</p>
      {redaction.isError && <AlerteErreur erreur={redaction.error} />}
      {code !== undefined && <p id={description} className="erreur-champ">{t(`commun.erreur.${code}`)}</p>}
      <form onSubmit={soumettre} noValidate>
        <CasesValeurs legende={t("surveillance.version.organismes")} nom="organismes" valeurs={parametres.organismes}
          descriptionId={description} />
        <CasesValeurs legende={t("surveillance.version.specimens")} nom="specimens" valeurs={parametres.specimens}
          descriptionId={description} />
        <ChampFormulaire libelle={t("surveillance.version.heures")} aide={t("surveillance.version.aideHeures")} nom="heures"
          erreur={redaction.error} />
        <ChampsExposition expositions={parametres.expositions ?? []} descriptionId={description} erreur={redaction.error} />
        <button type="submit" disabled={redaction.isPending}>{t("surveillance.version.enregistrer")}</button>
      </form>
    </ModaleDialogue>
  );
}

import type { SyntheticEvent } from "react";
import { useTranslation } from "react-i18next";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { ChampFormulaire, valeurDuChamp } from "../../../commun/ui/composant/ChampFormulaire";
import { ModaleDialogue } from "../../../commun/ui/composant/ModaleDialogue";
import { useSimuler } from "../../application/cas-utilisation/useCommandesSurveillance";
import type { Definition, Version } from "../../domaine/modele/Surveillance";

interface Proprietes {
  readonly definition: Definition;
  readonly version: Version;
  readonly onFermer: () => void;
}

/** Simulation d'une version sur les résultats déjà reçus (ST-03, CA-3) : aucun cas n'est créé. */
export function ModaleSimulation({ definition, version, onFermer }: Proprietes) {
  const { t } = useTranslation();
  const simulation = useSimuler(definition.id, version.numero);
  const soumettre = (evenement: SyntheticEvent<HTMLFormElement>) => {
    evenement.preventDefault();
    simulation.mutate(Number(valeurDuChamp(new FormData(evenement.currentTarget), "jours")));
  };
  return (
    <ModaleDialogue titre={t("surveillance.simulation.titre", { code: definition.code, numero: version.numero })} onFermer={onFermer}>
      {simulation.isError && <AlerteErreur erreur={simulation.error} />}
      <form onSubmit={soumettre} noValidate>
        <ChampFormulaire libelle={t("surveillance.simulation.jours")} aide={t("surveillance.simulation.aideJours")} nom="jours"
          erreur={simulation.error} />
        <button type="submit" disabled={simulation.isPending}>{t("surveillance.simulation.lancer")}</button>
      </form>
      {simulation.data !== undefined && (
        <p role="status">
          {t("surveillance.simulation.resultat", { evalues: simulation.data.resultatsEvalues, candidats: simulation.data.candidats })}
          {simulation.data.estTronquee && ` ${t("surveillance.simulation.tronquee")}`}
        </p>
      )}
    </ModaleDialogue>
  );
}

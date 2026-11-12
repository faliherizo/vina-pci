import { useTranslation } from "react-i18next";
import { ChampFormulaire } from "../../../commun/ui/composant/ChampFormulaire";
import type { ValeurCatalogue } from "../../domaine/modele/Surveillance";
import { CasesValeurs } from "./CasesValeurs";

interface Proprietes {
  readonly expositions: readonly ValeurCatalogue[];
  readonly descriptionId: string | undefined;
  readonly erreur: unknown;
}

/** Critère d'exposition (ST-03 bis, règle 5) : proposé seulement quand le tenant a désigné ses types d'exposition. */
export function ChampsExposition({ expositions, descriptionId, erreur }: Proprietes) {
  const { t } = useTranslation();
  if (expositions.length === 0) return null;
  return (
    <>
      <CasesValeurs legende={t("surveillance.version.expositions")} nom="expositions" valeurs={expositions} descriptionId={descriptionId} />
      <ChampFormulaire libelle={t("surveillance.version.heuresExposition")} aide={t("surveillance.version.aideHeuresExposition")}
        nom="heuresExposition" erreur={erreur} />
      <ChampFormulaire libelle={t("surveillance.version.heuresRetrait")} aide={t("surveillance.version.aideHeuresRetrait")}
        nom="heuresRetrait" erreur={erreur} />
    </>
  );
}

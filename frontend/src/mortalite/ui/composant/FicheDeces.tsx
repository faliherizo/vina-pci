import { useTranslation } from "react-i18next";
import type { Deces, InstallationMortalite } from "../../domaine/modele/Mortalite";
import { libelleInstallation } from "../../domaine/regle/libelleMortalite";

interface Proprietes {
  readonly deces: Deces;
  readonly installations: readonly InstallationMortalite[];
}

/** Décès actif du patient : date, installation, cause, imputabilité et déclaration. */
export function FicheDeces({ deces, installations }: Proprietes) {
  const { t, i18n } = useTranslation();
  const moment = new Intl.DateTimeFormat(i18n.language, { dateStyle: "medium", timeStyle: "short" }).format(new Date(deces.declareLe));
  return (
    <dl>
      <dt>{t("mortalite.champ.date")}</dt>
      <dd>{deces.date}</dd>
      <dt>{t("mortalite.champ.installation")}</dt>
      <dd>{libelleInstallation(installations, deces.installationId)}</dd>
      <dt>{t("mortalite.champ.cause")}</dt>
      <dd>{deces.cause}</dd>
      <dt>{t("mortalite.champ.imputabilite")}</dt>
      <dd>{t(`mortalite.imputabilite.${deces.imputabilite}`, { defaultValue: deces.imputabilite })}</dd>
      <dt>{t("mortalite.declarePar")}</dt>
      <dd>{t("mortalite.auteurDeclaration", { auteur: deces.declarePar, moment })}</dd>
    </dl>
  );
}

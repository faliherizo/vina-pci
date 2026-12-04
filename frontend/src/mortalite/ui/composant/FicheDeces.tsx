import { useTranslation } from "react-i18next";
import type { Deces, InstallationMortalite } from "../../domaine/modele/Mortalite";
import { libelleInstallation, systemeDeLAuteur } from "../../domaine/regle/libelleMortalite";

interface Proprietes {
  readonly deces: Deces;
  readonly installations: readonly InstallationMortalite[];
}

/** Auteur lisible : une personne par son sujet, l'ADT par son système source (ST-34). */
function useAuteur(): (auteur: string) => string {
  const { t } = useTranslation();
  return (auteur) => {
    const systeme = systemeDeLAuteur(auteur);
    return systeme === null ? auteur : t("mortalite.origine.auteurInterface", { systeme });
  };
}

/**
 * Décès actif du patient : date, installation, cause (« à compléter » si l'ADT ne l'a pas transmise), imputabilité, déclaration,
 * et provenance écrite en toutes lettres (ST-34, R-9) : origine de la date et de la cause, date saisie remplacée, dernière modification.
 */
export function FicheDeces({ deces, installations }: Proprietes) {
  const { t, i18n } = useTranslation();
  const auteur = useAuteur();
  const formatMoment = new Intl.DateTimeFormat(i18n.language, { dateStyle: "medium", timeStyle: "short" });
  const { origine } = deces;
  return (
    <dl>
      <dt>{t("mortalite.champ.date")}</dt>
      <dd>{deces.date}</dd>
      <dt>{t("mortalite.origine.date")}</dt>
      <dd>{t(`mortalite.origine.${origine.date}`)}</dd>
      {origine.dateSaisieRemplacee !== null && (
        <>
          <dt>{t("mortalite.origine.dateSaisieRemplacee")}</dt>
          <dd>{origine.dateSaisieRemplacee}</dd>
        </>
      )}
      <dt>{t("mortalite.champ.installation")}</dt>
      <dd>{libelleInstallation(installations, deces.installationId)}</dd>
      <dt>{t("mortalite.champ.cause")}</dt>
      <dd>{deces.cause ?? t("mortalite.causeACompleter")}</dd>
      {origine.cause !== null && (
        <>
          <dt>{t("mortalite.origine.cause")}</dt>
          <dd>{t(`mortalite.origine.${origine.cause}`)}</dd>
        </>
      )}
      <dt>{t("mortalite.champ.imputabilite")}</dt>
      <dd>{t(`mortalite.imputabilite.${deces.imputabilite}`, { defaultValue: deces.imputabilite })}</dd>
      <dt>{t("mortalite.declarePar")}</dt>
      <dd>{t("mortalite.auteurDeclaration", { auteur: auteur(deces.declarePar), moment: formatMoment.format(new Date(deces.declareLe)) })}</dd>
      {origine.modifiePar !== null && origine.modifieLe !== null && (
        <>
          <dt>{t("mortalite.origine.modifiePar")}</dt>
          <dd>{t("mortalite.auteurDeclaration", { auteur: auteur(origine.modifiePar), moment: formatMoment.format(new Date(origine.modifieLe)) })}</dd>
        </>
      )}
    </dl>
  );
}

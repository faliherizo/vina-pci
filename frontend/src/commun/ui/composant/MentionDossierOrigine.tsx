import { useTranslation } from "react-i18next";
import { Link } from "react-router";
import { estDossierAbsorbe, referenceDossier } from "../../domaine/regle/dossierOrigine";

interface Proprietes {
  /** Dossier dont la fiche est affichée. */
  readonly patient?: string | undefined;
  /** Dossier auquel la donnée est rattachée. */
  readonly origine: string;
}

/**
 * Mention textuelle du dossier d'origine d'une donnée venue d'un dossier absorbé (vue consolidée, ST-38 b, R-12) et lien vers sa
 * fiche ; rien pour une donnée du dossier consulté. Le texte porte l'information : jamais la seule couleur.
 */
export function MentionDossierOrigine({ patient, origine }: Proprietes) {
  const { t } = useTranslation();
  if (patient === undefined || !estDossierAbsorbe(patient, origine)) return null;
  const reference = referenceDossier(origine);
  return (
    <span className="mention-origine">
      {t("commun.dossierOrigine.mention", { reference })}{" "}
      <Link to={`/patients/${encodeURIComponent(origine)}`}>{t("commun.dossierOrigine.lien", { reference })}</Link>
    </span>
  );
}

/** Texte qui remplace une action sur une donnée d'un dossier absorbé : elle se modifie depuis la fiche de son dossier d'origine. */
export function LectureSeuleDossierOrigine() {
  const { t } = useTranslation();
  return <>{t("commun.dossierOrigine.lectureSeule")}</>;
}

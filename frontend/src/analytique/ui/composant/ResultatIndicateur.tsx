import { useTranslation } from "react-i18next";
import { libelleTraduit } from "../../../commun/domaine/regle/libelleTraduit";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { useEnregistrerFichier } from "../../../commun/ui/composant/useEnregistrerFichier";
import { useExporterResultat } from "../../application/cas-utilisation/useCommandesAnalytique";
import type { DemandeResultat, InstallationAnalytique, ResultatIndicateur as Resultat } from "../../domaine/modele/Analytique";
import { FORMATS_EXPORT, libelleInstallation } from "../../domaine/regle/libelleAnalytique";

interface Proprietes {
  readonly resultat: Resultat;
  readonly demande: DemandeResultat;
  readonly installations: readonly InstallationAnalytique[];
}

/**
 * Résultat d'un indicateur (CA-1) avec sa définition, sa version (CA-5), son périmètre, sa période et ses exports (EF-009) ; sur toute la
 * portée (ST-36, mission), pas d'export : l'export porte sur une installation.
 */
export function ResultatIndicateur({ resultat, demande, installations }: Proprietes) {
  const { t, i18n } = useTranslation();
  const exporter = useExporterResultat();
  const enregistrer = useEnregistrerFichier();
  const indicateur = resultat.indicateur;
  return (
    <section aria-labelledby="titre-resultat">
      <h3 id="titre-resultat">{`${indicateur.code} — ${libelleTraduit(indicateur.libelles, i18n.language, indicateur.code)}`}</h3>
      <dl className="resultat">
        <dt>{t("analytique.resultat.valeur")}</dt>
        <dd>{resultat.valeur === null ? t("analytique.resultat.nonCalculable")
          : t("analytique.resultat.taux", { valeur: resultat.valeur, multiplicateur: indicateur.formule.multiplicateur })}</dd>
        <dt>{t("analytique.resultat.numerateur")}</dt>
        <dd>{resultat.numerateur}</dd>
        <dt>{t("analytique.resultat.denominateur")}</dt>
        <dd>{resultat.denominateur}</dd>
        <dt>{t("analytique.indicateurs.version")}</dt>
        <dd>{indicateur.version}</dd>
        <dt>{t("analytique.resultat.perimetre")}</dt>
        <dd>{resultat.installationId === null ? t("analytique.toutePortee") : libelleInstallation(installations, resultat.installationId)}</dd>
        <dt>{t("analytique.resultat.periode")}</dt>
        <dd>{t("analytique.resultat.duAu", { debut: resultat.debut, fin: resultat.fin })}</dd>
      </dl>
      {exporter.isError && <AlerteErreur erreur={exporter.error} />}
      {resultat.installationId !== null && (
        <div className="actions">
          {FORMATS_EXPORT.map((format) => (
            <button key={format} type="button" disabled={exporter.isPending}
              onClick={() => { exporter.mutate({ demande, format }, { onSuccess: enregistrer }); }}>
              {t("analytique.resultat.exporter", { format })}
            </button>
          ))}
        </div>
      )}
    </section>
  );
}

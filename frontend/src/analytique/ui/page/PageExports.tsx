import { useState, type SyntheticEvent } from "react";
import { useTranslation } from "react-i18next";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { ChampFormulaire, valeurDuChamp } from "../../../commun/ui/composant/ChampFormulaire";
import { ChampSelection } from "../../../commun/ui/composant/ChampSelection";
import { useEnregistrerFichier } from "../../../commun/ui/composant/useEnregistrerFichier";
import { useExporterCas } from "../../application/cas-utilisation/useCommandesAnalytique";
import { useInstallationsAnalytique, useParametresAnalytique } from "../../application/cas-utilisation/useLecturesAnalytique";
import { FORMATS_EXPORT, libelleValeur } from "../../domaine/regle/libelleAnalytique";

/**
 * Exports et extractions (UI-12, ST-08) : liste des cas d'un programme, dé-identifiée par défaut (CA-2) ; nominative seulement avec
 * la permission et un motif, chaque patient étant consigné au journal de consultation avant la remise du fichier (CA-3).
 */
export function PageExports() {
  const { t, i18n } = useTranslation();
  const installations = useInstallationsAnalytique().data ?? [];
  const programmes = useParametresAnalytique().data?.programmes ?? [];
  const exporter = useExporterCas();
  const enregistrer = useEnregistrerFichier();
  const [remis, setRemis] = useState<string | null>(null);
  const soumettre = (evenement: SyntheticEvent<HTMLFormElement>) => {
    evenement.preventDefault();
    const donnees = new FormData(evenement.currentTarget);
    exporter.mutate({ programmeId: valeurDuChamp(donnees, "programmeId"), installationId: valeurDuChamp(donnees, "installationId"),
      debut: valeurDuChamp(donnees, "debut"), fin: valeurDuChamp(donnees, "fin"), format: valeurDuChamp(donnees, "format"),
      nominatif: donnees.get("nominatif") !== null, motif: valeurDuChamp(donnees, "motif") },
    { onSuccess: (fichier) => { enregistrer(fichier); setRemis(fichier.nom); } });
  };
  return (
    <main>
      <h1>{t("analytique.exports.titre")}</h1>
      <p>{t("analytique.exports.explication")}</p>
      <form onSubmit={soumettre} noValidate aria-label={t("analytique.exports.preparer")}>
        <ChampSelection libelle={t("analytique.formule.programme")} nom="programmeId" optionVide={t("analytique.choisir")} erreur={exporter.error}
          options={programmes.map((valeur) => ({ valeur: valeur.id, libelle: libelleValeur(programmes, valeur.id, i18n.language) }))} />
        <ChampSelection libelle={t("analytique.champ.installation")} nom="installationId" optionVide={t("analytique.toutePortee")}
          options={installations.map((installation) => ({ valeur: installation.id, libelle: `${installation.code} — ${installation.nom}` }))}
          erreur={exporter.error} />
        <ChampFormulaire libelle={t("analytique.champ.debut")} nom="debut" type="date" erreur={exporter.error} />
        <ChampFormulaire libelle={t("analytique.champ.fin")} nom="fin" type="date" erreur={exporter.error} />
        <ChampSelection libelle={t("analytique.exports.format")} nom="format" erreur={exporter.error}
          options={FORMATS_EXPORT.map((format) => ({ valeur: format, libelle: t(`analytique.exports.formats.${format}`) }))} />
        <label className="case"><input type="checkbox" name="nominatif" />{t("analytique.exports.nominatif")}</label>
        <ChampFormulaire libelle={t("analytique.exports.motif")} nom="motif" erreur={exporter.error} aide={t("analytique.exports.motifAide")} />
        <button type="submit" disabled={exporter.isPending}>{t("analytique.exports.exporter")}</button>
      </form>
      {exporter.isError && <AlerteErreur erreur={exporter.error} />}
      {remis !== null && <p role="status">{t("analytique.exports.remis", { nom: remis })}</p>}
    </main>
  );
}

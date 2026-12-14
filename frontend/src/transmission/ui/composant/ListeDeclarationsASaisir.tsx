import { useTranslation } from "react-i18next";
import { Link } from "react-router";
import type { Transmission } from "../../domaine/modele/Transmission";

interface Proprietes {
  readonly legende: string;
  readonly declarations: readonly Transmission[];
  /** Déclarations en exception : le motif du refus de SI-SPIN est montré. */
  readonly avecMotif: boolean;
  readonly onSaisir: (transmission: string) => void;
}

/**
 * Déclarations à saisir à la main dans SI-SPIN (ST-76, CA-3), ou refusées par SI-SPIN avec leur motif : moment de la décision préparée, fiche du patient où lire les données à
 * reporter (dossier, date de naissance, sexe, cas), puis marquage de la saisie.
 */
export function ListeDeclarationsASaisir({ legende, declarations, avecMotif, onSaisir }: Proprietes) {
  const { t, i18n } = useTranslation();
  const moment = new Intl.DateTimeFormat(i18n.language, { dateStyle: "short", timeStyle: "short" });
  return (
    <table>
      <caption>{legende}</caption>
      <thead>
        <tr>
          <th scope="col">{t("transmission.file.prepareeLe")}</th>
          <th scope="col">{t("transmission.file.nature")}</th>
          {avecMotif && <th scope="col">{t("transmission.file.motif")}</th>}
          <th scope="col">{t("transmission.aSaisir.patient")}</th>
          <th scope="col">{t("transmission.aSaisir.action")}</th>
        </tr>
      </thead>
      <tbody>
        {declarations.map((declaration) => (
          <tr key={declaration.id}>
            <td>{moment.format(new Date(declaration.prepareeLe))}</td>
            <td>{t(`transmission.nature.${declaration.nature}`)}</td>
            {avecMotif && (
              <td>{declaration.motif === null ? "—" : t(`transmission.motif.${declaration.motif}`, { defaultValue: declaration.motif })}</td>
            )}
            <td>
              {declaration.patient === null ? t("transmission.aSaisir.patientInconnu") : (
                <Link to={`/patients/${declaration.patient}`}>{t("transmission.aSaisir.ouvrirFiche")}</Link>
              )}
            </td>
            <td>
              <button type="button" onClick={() => { onSaisir(declaration.id); }}>{t("transmission.aSaisir.marquer")}</button>
            </td>
          </tr>
        ))}
      </tbody>
    </table>
  );
}

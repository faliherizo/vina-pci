import { useTranslation } from "react-i18next";
import { Link } from "react-router";
import type { InstallationParcours, RendezVousAttendu } from "../../domaine/modele/Parcours";

interface Proprietes {
  readonly rendezVous: readonly RendezVousAttendu[];
  readonly installations: readonly InstallationParcours[];
}

/** Porteurs attendus (ST-51, UI-92) : date et heure, clinique, installation, lien vers la fiche ; rien de nominatif. */
export function TableauRendezVousAttendus({ rendezVous, installations }: Proprietes) {
  const { t, i18n } = useTranslation();
  const moment = new Intl.DateTimeFormat(i18n.language, { dateStyle: "medium", timeStyle: "short" });
  const installation = (id: string) => installations.find((candidate) => candidate.id === id)?.code ?? id;
  return (
    <table>
      <caption>{t("parcours.rendezVousAttendus.tableau")}</caption>
      <thead>
        <tr>
          <th scope="col">{t("parcours.rendezVousAttendus.colonne.debut")}</th>
          <th scope="col">{t("parcours.rendezVousAttendus.colonne.clinique")}</th>
          <th scope="col">{t("parcours.rendezVousAttendus.colonne.installation")}</th>
          <th scope="col">{t("parcours.rendezVousAttendus.colonne.patient")}</th>
        </tr>
      </thead>
      <tbody>
        {rendezVous.map((attendu) => (
          <tr key={attendu.id}>
            <th scope="row">{moment.format(new Date(attendu.debut))}</th>
            <td>{attendu.clinique ?? t("parcours.rendezVousAttendus.sansClinique")}</td>
            <td>{installation(attendu.installationId)}</td>
            <td><Link to={`/patients/${encodeURIComponent(attendu.patientId)}`}>{t("parcours.liste.fiche")}</Link></td>
          </tr>
        ))}
      </tbody>
    </table>
  );
}

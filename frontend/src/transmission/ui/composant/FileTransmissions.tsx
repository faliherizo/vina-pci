import { useTranslation } from "react-i18next";
import type { Transmission } from "../../domaine/modele/Transmission";

interface Proprietes {
  readonly transmissions: readonly Transmission[];
}

/** File des transmissions, de la plus récente à la plus ancienne : destination, nature, statut, tentatives, prochain essai et motif. */
export function FileTransmissions({ transmissions }: Proprietes) {
  const { t, i18n } = useTranslation();
  const moment = new Intl.DateTimeFormat(i18n.language, { dateStyle: "short", timeStyle: "short" });
  return (
    <table>
      <caption>{t("transmission.file.tableau")}</caption>
      <thead>
        <tr>
          <th scope="col">{t("transmission.file.prepareeLe")}</th>
          <th scope="col">{t("transmission.file.destination")}</th>
          <th scope="col">{t("transmission.file.nature")}</th>
          <th scope="col">{t("transmission.file.statut")}</th>
          <th scope="col">{t("transmission.file.tentatives")}</th>
          <th scope="col">{t("transmission.file.prochainEssai")}</th>
          <th scope="col">{t("transmission.file.motif")}</th>
        </tr>
      </thead>
      <tbody>
        {transmissions.map((transmission) => (
          <tr key={transmission.id}>
            <td>{moment.format(new Date(transmission.prepareeLe))}</td>
            <td>{t(`transmission.destination.${transmission.destination}`)}</td>
            <td>{t(`transmission.nature.${transmission.nature}`)}</td>
            <td>{t(`transmission.statut.${transmission.statut}`)}</td>
            <td>{transmission.tentatives}</td>
            <td>{transmission.statut === "EN_ATTENTE" ? moment.format(new Date(transmission.prochainEssai)) : "—"}</td>
            <td>{transmission.motif === null ? "—" : t(`transmission.motif.${transmission.motif}`, { defaultValue: transmission.motif })}</td>
          </tr>
        ))}
      </tbody>
    </table>
  );
}

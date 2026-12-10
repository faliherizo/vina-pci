import { useTranslation } from "react-i18next";
import { Link } from "react-router";
import type { ResumeBillet } from "../../domaine/modele/Billet";
import { Echeance, LibellePriorite, LibelleStatut } from "./LibellesBillet";
import { useFormatMoment } from "./useFormatMoment";

interface Proprietes {
  readonly legende: string;
  readonly billets: readonly ResumeBillet[];
  /** Préfixe du lien vers la fiche : `/soutien/billets` (demandeur) ou `/plateforme/billets` (éditeur). */
  readonly racine: string;
  /** Colonne « Tenant » de la file de l'éditeur. */
  readonly avecTenant: boolean;
}

/** Page de billets reçue du serveur ; la pagination est rendue par la page qui la lit. */
export function TableauBillets({ legende, billets, racine, avecTenant }: Proprietes) {
  const { t } = useTranslation();
  const moment = useFormatMoment();
  return (
    <table>
      <caption>{legende}</caption>
      <thead>
        <tr>
          <th scope="col">{t("soutien.colonnes.titre")}</th>
          {avecTenant && <th scope="col">{t("soutien.colonnes.tenant")}</th>}
          <th scope="col">{t("soutien.colonnes.priorite")}</th>
          <th scope="col">{t("soutien.colonnes.statut")}</th>
          <th scope="col">{t("soutien.colonnes.creeLe")}</th>
          <th scope="col">{t("soutien.colonnes.echeance")}</th>
        </tr>
      </thead>
      <tbody>
        {billets.map((billet) => (
          <tr key={billet.id}>
            <td><Link to={`${racine}/${encodeURIComponent(billet.id)}`}>{billet.titre}</Link></td>
            {avecTenant && <td>{billet.locataireCode}</td>}
            <td><LibellePriorite priorite={billet.priorite} /></td>
            <td><LibelleStatut statut={billet.statut} /></td>
            <td>{moment(billet.creeLe)}</td>
            <td><Echeance moment={moment(billet.echeance)} estEnRetard={billet.estEnRetard} /></td>
          </tr>
        ))}
      </tbody>
    </table>
  );
}

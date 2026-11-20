import { useTranslation } from "react-i18next";
import { Link } from "react-router";
import type { CodeClinique, SejourListe } from "../../domaine/modele/Parcours";
import { libelleClinique } from "../../domaine/regle/libelleClinique";

/** Séjours d'une page de la liste (ST-16 a) : aucun nom de patient, la fiche est un lien. */
export function TableauSejours({ sejours }: { readonly sejours: readonly SejourListe[] }) {
  const { t, i18n } = useTranslation();
  const moment = new Intl.DateTimeFormat(i18n.language, { dateStyle: "short", timeStyle: "short" });
  const code = (valeur: CodeClinique | null) => (valeur === null ? "—"
    : libelleClinique(valeur, i18n.language) ?? t("parcours.nonTraduit", { code: valeur.code }));
  return (
    <table>
      <caption>{t("parcours.liste.tableau")}</caption>
      <thead>
        <tr>
          <th scope="col">{t("parcours.liste.colonne.admission")}</th>
          <th scope="col">{t("parcours.liste.colonne.duree")}</th>
          <th scope="col">{t("parcours.clinique.specialite")}</th>
          <th scope="col">{t("parcours.clinique.raison")}</th>
          <th scope="col">{t("parcours.clinique.medecin")}</th>
          <th scope="col">{t("parcours.liste.colonne.actions")}</th>
        </tr>
      </thead>
      <tbody>
        {sejours.map((sejour) => (
          <tr key={sejour.id}>
            <td>{`${moment.format(new Date(sejour.admisLe))} · ${t("parcours.visite", { numero: sejour.numeroVisite })}`}</td>
            <td>{t("parcours.liste.jours", { count: sejour.dureeJours })}{sejour.sortiLe === null ? ` (${t("parcours.liste.enCours")})` : ""}</td>
            <td>{code(sejour.clinique.specialite)}</td>
            <td>{code(sejour.clinique.raison)}</td>
            <td>{sejour.clinique.medecin === null ? "—" : `${sejour.clinique.medecin.nom} (${sejour.clinique.medecin.code})`.trim()}</td>
            <td><Link to={`/patients/${encodeURIComponent(sejour.patientId)}`}>{t("parcours.liste.fiche")}</Link></td>
          </tr>
        ))}
      </tbody>
    </table>
  );
}

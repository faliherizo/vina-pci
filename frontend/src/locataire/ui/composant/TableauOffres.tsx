import { useTranslation } from "react-i18next";
import type { Offre } from "../../domaine/modele/Locataire";

interface Proprietes {
  readonly offres: readonly Offre[];
  readonly onModifier: (offre: Offre) => void;
}

/** Catalogue des offres (MT-10 b, UI-55) : modules inclus et optionnels, licences ; la modification passe par une modale. */
export function TableauOffres({ offres, onModifier }: Proprietes) {
  const { t } = useTranslation();
  const libelles = (codes: readonly string[]) => (codes.length === 0 ? "—"
    : codes.map((code) => t(`plateforme.module.${code}`, { defaultValue: code })).join(", "));
  return (
    <table>
      <caption>{t("plateforme.offres.tableau")}</caption>
      <thead>
        <tr>
          <th scope="col">{t("plateforme.offres.code")}</th>
          <th scope="col">{t("plateforme.offres.nom")}</th>
          <th scope="col">{t("plateforme.offres.inclus")}</th>
          <th scope="col">{t("plateforme.offres.optionnels")}</th>
          <th scope="col">{t("plateforme.offres.licencesIncluses")}</th>
          <th scope="col">{t("plateforme.offres.plafond")}</th>
          <th scope="col">{t("plateforme.offres.actions")}</th>
        </tr>
      </thead>
      <tbody>
        {offres.map((offre) => (
          <tr key={offre.id}>
            <td>{offre.code}</td>
            <td>{offre.nom}</td>
            <td>{libelles(offre.modulesInclus)}</td>
            <td>{libelles(offre.modulesOptionnels)}</td>
            <td>{offre.licencesIncluses}</td>
            <td>{offre.plafondLicences ?? t("plateforme.offres.sansPlafond")}</td>
            <td>
              <button type="button" onClick={() => { onModifier(offre); }}
                aria-label={t("plateforme.offres.modifierNommee", { nom: offre.nom })}>{t("plateforme.offres.modifier")}</button>
            </td>
          </tr>
        ))}
      </tbody>
    </table>
  );
}

import { useTranslation } from "react-i18next";
import type { DetailEclosion } from "../../domaine/modele/Eclosion";
import { ligneDuTemps } from "../../domaine/regle/ligneDuTemps";

/** Ligne du temps de l'éclosion (EF-008, CA-4) : liste ordonnée, lisible sans graphique. */
export function LigneDuTemps({ detail }: { readonly detail: DetailEclosion }) {
  const { t } = useTranslation();
  return (
    <ol className="ligne-du-temps" aria-label={t("eclosion.ligneDuTemps")}>
      {ligneDuTemps(detail).map((jalon) => (
        <li key={`${jalon.nature}-${jalon.casId ?? jalon.date}`}>
          <strong>{jalon.date}</strong>{" — "}
          {jalon.nature === "cas" ? t("eclosion.jalon.cas", { justification: jalon.justification }) : t(`eclosion.jalon.${jalon.nature}`)}
        </li>
      ))}
    </ol>
  );
}

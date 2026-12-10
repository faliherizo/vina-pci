import { useTranslation } from "react-i18next";
import type { Priorite, StatutBillet } from "../../domaine/modele/Billet";

/** Priorité écrite en toutes lettres (« P1 — Haute ») : jamais signalée par la seule couleur (1.4.1). */
export function LibellePriorite({ priorite }: { readonly priorite: Priorite }) {
  const { t } = useTranslation();
  return <span className={`priorite priorite-${priorite.toLowerCase()}`}>{t(`soutien.priorite.${priorite}`)}</span>;
}

export function LibelleStatut({ statut }: { readonly statut: StatutBillet }) {
  const { t } = useTranslation();
  return <>{t(`soutien.statut.${statut}`)}</>;
}

/** Échéance de l'étape en cours ; un retard est écrit « En retard », doublé d'une bordure. */
export function Echeance({ moment, estEnRetard }: { readonly moment: string; readonly estEnRetard: boolean }) {
  const { t } = useTranslation();
  return (
    <>
      {moment}
      {estEnRetard && <> <strong className="retard">{t("soutien.enRetard")}</strong></>}
    </>
  );
}

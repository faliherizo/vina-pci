import { useTranslation } from "react-i18next";

/** Taux de rejet en pourcentage, écrit selon la langue de l'interface (« 12,5 % » en fr-CA, « 12.5% » en en-CA ; ST-47). */
export function useFormatTaux(): (taux: number) => string {
  const { i18n } = useTranslation();
  const format = new Intl.NumberFormat(i18n.language, { style: "percent", maximumFractionDigits: 1 });
  return (taux: number) => format.format(taux / 100);
}

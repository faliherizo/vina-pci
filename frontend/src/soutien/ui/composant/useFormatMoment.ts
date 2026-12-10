import { useTranslation } from "react-i18next";

/** Date et heure dans la langue de l'interface (fuseau du navigateur) ; une valeur absente donne un tiret. */
export function useFormatMoment(): (iso: string | null) => string {
  const { i18n } = useTranslation();
  const format = new Intl.DateTimeFormat(i18n.language, { dateStyle: "medium", timeStyle: "short" });
  return (iso) => (iso === null ? "—" : format.format(new Date(iso)));
}

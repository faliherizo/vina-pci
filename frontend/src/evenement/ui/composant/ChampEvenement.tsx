import { useTranslation } from "react-i18next";
import { libelleTraduit } from "../../../commun/domaine/regle/libelleTraduit";
import { ChampFormulaire } from "../../../commun/ui/composant/ChampFormulaire";
import { ChampSelection } from "../../../commun/ui/composant/ChampSelection";
import type { ChampSaisie } from "../../domaine/modele/Evenement";
import { libelleOption } from "../../domaine/regle/libelleEvenement";

interface Proprietes {
  readonly champ: ChampSaisie;
  readonly erreur: unknown;
}

/** Champ d'événement rendu selon son type (MT-06 b, règle 4) ; nommé « valeurs.<code> » pour recevoir l'erreur de l'API. */
export function ChampEvenement({ champ, erreur }: Proprietes) {
  const { t, i18n } = useTranslation();
  const nom = `valeurs.${champ.code}`;
  const libelle = `${libelleTraduit(champ.libelles, i18n.language, champ.code)}${champ.estObligatoire ? ` ${t("evenement.obligatoire")}` : ""}`;
  if (champ.type === "LISTE" || champ.type === "BOOLEEN") {
    const options = champ.type === "LISTE"
      ? champ.options.map((option) => ({ valeur: option.id, libelle: libelleOption(option, option.id, i18n.language) }))
      : [{ valeur: "true", libelle: t("evenement.oui") }, { valeur: "false", libelle: t("evenement.non") }];
    return <ChampSelection libelle={libelle} nom={nom} optionVide={t("evenement.choisir")} options={options} erreur={erreur} />;
  }
  const aide = champ.type === "NOMBRE" ? t("evenement.aideNombre", { minimum: champ.minimum ?? "—", maximum: champ.maximum ?? "—" }) : undefined;
  return <ChampFormulaire libelle={libelle} nom={nom} type={champ.type === "DATE" ? "date" : "text"} erreur={erreur}
    {...(aide === undefined ? {} : { aide })} />;
}

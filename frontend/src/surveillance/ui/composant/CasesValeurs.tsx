import { useTranslation } from "react-i18next";
import { libelleTraduit } from "../../../commun/domaine/regle/libelleTraduit";
import type { ValeurCatalogue } from "../../domaine/modele/Surveillance";

interface Proprietes {
  readonly legende: string;
  readonly nom: string;
  readonly valeurs: readonly ValeurCatalogue[];
  readonly descriptionId: string | undefined;
}

/** Cases à cocher des valeurs en vigueur d'un catalogue (cibles de 44 px, classe `case`) ; aucune valeur : message explicite. */
export function CasesValeurs({ legende, nom, valeurs, descriptionId }: Proprietes) {
  const { t, i18n } = useTranslation();
  const enVigueur = valeurs.filter((valeur) => valeur.estEnVigueur);
  return (
    <fieldset aria-describedby={descriptionId}>
      <legend>{legende}</legend>
      {enVigueur.length === 0 && <p>{t("surveillance.version.aucuneValeur")}</p>}
      {enVigueur.map((valeur) => (
        <label key={valeur.id} className="case">
          <input type="checkbox" name={nom} value={valeur.id} />
          {` ${valeur.code} — ${libelleTraduit(valeur.libelles, i18n.language, valeur.code)}`}
        </label>
      ))}
    </fieldset>
  );
}

import { useTranslation } from "react-i18next";
import { libelleTraduit } from "../../../commun/domaine/regle/libelleTraduit";
import type { Evenement } from "../../domaine/modele/Evenement";
import { valeurAffichee } from "../../domaine/regle/libelleEvenement";

/** Événements du patient, du plus récent au plus ancien, chacun lu selon la version de son formulaire (MT-06 b, CA-4). */
export function TableauEvenements({ evenements }: { readonly evenements: readonly Evenement[] }) {
  const { t, i18n } = useTranslation();
  const valeurs = (evenement: Evenement) => (evenement.formulaire?.champs ?? []).flatMap((champ) => {
    const valeur = valeurAffichee(evenement, champ, i18n.language);
    const texte = champ.type === "BOOLEEN" && valeur !== null ? t(valeur === "true" ? "evenement.oui" : "evenement.non") : valeur;
    return texte === null ? [] : [`${libelleTraduit(champ.libelles, i18n.language, champ.code)} : ${texte}`];
  });
  return (
    <table>
      <caption>{t("evenement.tableau")}</caption>
      <thead>
        <tr>
          <th scope="col">{t("evenement.moment")}</th>
          <th scope="col">{t("evenement.formulaire")}</th>
          <th scope="col">{t("evenement.valeurs")}</th>
          <th scope="col">{t("evenement.saisiPar")}</th>
        </tr>
      </thead>
      <tbody>
        {evenements.map((evenement) => (
          <tr key={evenement.id}>
            <td>{evenement.moment.replace("T", " ").slice(0, 16)}</td>
            <td>{t("evenement.versionDe", { formulaire: evenement.formulaire === null ? "—"
              : libelleTraduit(evenement.formulaire.libelles, i18n.language, evenement.formulaire.code), version: evenement.version })}</td>
            <td>{valeurs(evenement).join(" · ")}</td>
            <td>{evenement.declarePar}</td>
          </tr>
        ))}
      </tbody>
    </table>
  );
}

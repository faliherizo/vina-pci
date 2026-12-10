import { useTranslation } from "react-i18next";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { useSyntheseBillets } from "../../application/cas-utilisation/useBilletsPlateforme";
import { PRIORITES } from "../../domaine/modele/Billet";

/** Synthèse de la file (ST-68, CA-4) : billets ouverts par priorité et en retard, annoncés à la mise à jour. */
export function SyntheseBillets() {
  const { t } = useTranslation();
  const synthese = useSyntheseBillets();
  return (
    <section aria-labelledby="titre-synthese">
      <h2 id="titre-synthese">{t("soutien.synthese.titre")}</h2>
      {synthese.isError && <AlerteErreur erreur={synthese.error} />}
      <div role="status">
        {synthese.data !== undefined && (
          <ul className="indicateurs">
            {PRIORITES.map((priorite) => (
              <li key={priorite} className="indicateur">
                <span className="indicateur-libelle">{t(`soutien.priorite.${priorite}`)}</span>
                <span className="indicateur-valeur">{synthese.data.ouvertsParPriorite[priorite]}</span>
              </li>
            ))}
            <li className="indicateur">
              <span className="indicateur-libelle">{t("soutien.synthese.enRetard")}</span>
              <span className="indicateur-valeur">{synthese.data.enRetard}</span>
            </li>
          </ul>
        )}
      </div>
    </section>
  );
}

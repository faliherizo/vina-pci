import { useState } from "react";
import { useTranslation } from "react-i18next";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { useExercices } from "../../application/cas-utilisation/useLecturesAnalytique";
import type { Exercice } from "../../domaine/modele/Analytique";
import { bornesExercice } from "../../domaine/regle/libelleAnalytique";
import { ModaleExercice } from "../modale/ModaleExercice";
import { NavigationListe } from "../../../commun/ui/composant/NavigationListe";
import { useListePaginee } from "../../../commun/ui/composant/useListePaginee";

/** Exercices du tenant : nom, nombre de périodes, bornes, correction des périodes ; filtrés par nom et paginés au-delà de dix (ST-58). */
function TableauExercices({ exercices, onCorriger }: { readonly exercices: readonly Exercice[];
  readonly onCorriger: (exercice: Exercice) => void }) {
  const { t } = useTranslation();
  const pages = useListePaginee(exercices, (exercice) => exercice.nom);
  return (
    <NavigationListe libelle={t("analytique.calendrier.exercices")} liste={pages} total={exercices.length}>
      <table>
        <caption>{t("analytique.calendrier.exercices")}</caption>
        <thead>
          <tr>
            <th scope="col">{t("analytique.calendrier.nom")}</th>
            <th scope="col">{t("analytique.calendrier.nombrePeriodes")}</th>
            <th scope="col">{t("analytique.resultat.periode")}</th>
            <th scope="col">{t("analytique.calendrier.actions")}</th>
          </tr>
        </thead>
        <tbody>
          {pages.visibles.map((exercice) => (
            <tr key={exercice.id}>
              <th scope="row">{exercice.nom}</th>
              <td>{exercice.periodes.length}</td>
              <td>{t("analytique.resultat.duAu", bornesExercice(exercice))}</td>
              <td>
                <button type="button" onClick={() => { onCorriger(exercice); }}
                  aria-label={t("analytique.calendrier.corriger", { nom: exercice.nom })}>{t("analytique.calendrier.corrigerCourt")}</button>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </NavigationListe>
  );
}

/** Calendrier financier du tenant (UI-63, ST-16 b, règle 11) : exercices et leurs périodes, utilisés par l'axe « période financière ». */
export function PageCalendrierFinancier() {
  const { t } = useTranslation();
  const exercices = useExercices();
  const [ouverte, setOuverte] = useState(false);
  const [corrige, setCorrige] = useState<Exercice | null>(null);
  return (
    <main>
      <h1>{t("analytique.calendrier.titre")}</h1>
      <p>{t("analytique.calendrier.explication")}</p>
      <div className="actions">
        <button type="button" onClick={() => { setOuverte(true); }}>{t("analytique.calendrier.nouveau")}</button>
      </div>
      {exercices.isPending && <p role="status">{t("commun.chargement")}</p>}
      {exercices.isError && <AlerteErreur erreur={exercices.error} />}
      {exercices.data?.length === 0 && <p>{t("analytique.calendrier.aucun")}</p>}
      {exercices.data !== undefined && exercices.data.length > 0 && <TableauExercices exercices={exercices.data} onCorriger={setCorrige} />}
      {ouverte && <ModaleExercice onFermer={() => { setOuverte(false); }} />}
      {corrige !== null && <ModaleExercice exercice={corrige} onFermer={() => { setCorrige(null); }} />}
    </main>
  );
}

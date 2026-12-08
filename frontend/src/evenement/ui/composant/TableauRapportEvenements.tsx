import { useTranslation } from "react-i18next";
import { Link } from "react-router";
import type { ChampSaisie, CompteValeur, EvenementRapporte, InstallationEvenement } from "../../domaine/modele/Evenement";
import { libelleValeurRapport } from "../../domaine/regle/libelleEvenement";
import { PaginationSiLongue } from "../../../commun/ui/composant/PaginationSiLongue";
import { SANS_FILTRE, useListePaginee } from "../../../commun/ui/composant/useListePaginee";

/** Répartition des événements par valeur du champ (ST-19, règle 3), du plus fréquent au moins fréquent. */
export function TableauRepartition({ repartition, champ }: { readonly repartition: readonly CompteValeur[]; readonly champ: ChampSaisie | undefined }) {
  const { t, i18n } = useTranslation();
  const pages = useListePaginee(repartition, SANS_FILTRE);
  return (
    <>
      <table>
        <caption>{t("evenement.rapport.repartition")}</caption>
        <thead>
          <tr>
            <th scope="col">{t("evenement.rapport.colonne.valeur")}</th>
            <th scope="col">{t("evenement.rapport.colonne.nombre")}</th>
          </tr>
        </thead>
        <tbody>
          {pages.visibles.map((compte) => (
            <tr key={compte.valeur ?? "∅"}>
              <th scope="row">{compte.valeur === null ? t("evenement.rapport.nonRenseigne") : libelleValeurRapport(champ, compte.valeur, i18n.language)}</th>
              <td>{compte.nombre}</td>
            </tr>
          ))}
        </tbody>
      </table>
      <PaginationSiLongue libelle={t("evenement.rapport.repartition")} liste={pages} />
    </>
  );
}

interface ProprietesDetail {
  readonly elements: readonly EvenementRapporte[];
  readonly champ: ChampSaisie | undefined;
  readonly installations: readonly InstallationEvenement[];
}

/** Détail des événements (ST-19, règle 3) : moment, installation, valeur ; la fiche du patient s'ouvre selon les droits, sans nom affiché. */
export function TableauDetailRapport({ elements, champ, installations }: ProprietesDetail) {
  const { t, i18n } = useTranslation();
  const date = new Intl.DateTimeFormat(i18n.language, { dateStyle: "medium", timeStyle: "short" });
  const installation = (id: string) => installations.find((candidate) => candidate.id === id)?.code ?? id;
  return (
    <table>
      <caption>{t("evenement.rapport.detail")}</caption>
      <thead>
        <tr>
          <th scope="col">{t("evenement.rapport.colonne.moment")}</th>
          <th scope="col">{t("evenement.rapport.colonne.installation")}</th>
          <th scope="col">{t("evenement.rapport.colonne.valeur")}</th>
          <th scope="col">{t("evenement.rapport.colonne.patient")}</th>
        </tr>
      </thead>
      <tbody>
        {elements.map((ligne) => (
          <tr key={ligne.evenement}>
            <th scope="row">{date.format(new Date(ligne.moment))}</th>
            <td>{installation(ligne.installationId)}</td>
            <td>{ligne.valeur === null ? t("evenement.rapport.nonRenseigne") : libelleValeurRapport(champ, ligne.valeur, i18n.language)}</td>
            <td><Link to={`/patients/${ligne.patientId}`}>{t("evenement.rapport.ouvrirFiche", { moment: date.format(new Date(ligne.moment)) })}</Link></td>
          </tr>
        ))}
      </tbody>
    </table>
  );
}

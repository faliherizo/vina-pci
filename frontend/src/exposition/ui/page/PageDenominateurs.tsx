import { useState, type SyntheticEvent } from "react";
import { useTranslation } from "react-i18next";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { ChampFormulaire, valeurDuChamp } from "../../../commun/ui/composant/ChampFormulaire";
import { ChampSelection } from "../../../commun/ui/composant/ChampSelection";
import {
  useDenominateurs, useInstallationsExposition, useParametresExposition,
} from "../../application/cas-utilisation/useLecturesExposition";
import type { DemandeDenominateurs, Denominateurs, ParametresExposition } from "../../domaine/modele/Exposition";
import { libelleValeur } from "../../domaine/regle/libelleValeur";
import { PaginationSiLongue } from "../../../commun/ui/composant/PaginationSiLongue";
import { SANS_FILTRE, useListePaginee } from "../../../commun/ui/composant/useListePaginee";

function Resultats({ denominateurs, parametres }: { readonly denominateurs: Denominateurs; readonly parametres: ParametresExposition }) {
  const { t, i18n } = useTranslation();
  const pages = useListePaginee(denominateurs.valeurs, SANS_FILTRE);
  return (
    <>
      <table>
        <caption>{t("exposition.denominateurs.resultats")}</caption>
        <thead>
          <tr>
            <th scope="col">{t("exposition.denominateurs.denominateur")}</th>
            <th scope="col">{t("exposition.denominateurs.mode")}</th>
            <th scope="col">{t("exposition.denominateurs.valeur")}</th>
          </tr>
        </thead>
        <tbody>
          <tr>
            <td>{t("exposition.denominateurs.patientsJours")}</td>
            <td>{t("exposition.mode.JOURS")}</td>
            <td>{denominateurs.patientsJours}</td>
          </tr>
          {pages.visibles.map((valeur) => (
            <tr key={valeur.typeId}>
              <td>{libelleValeur(parametres.types, valeur.typeId, i18n.language)}</td>
              <td>{t(`exposition.mode.${valeur.mode}`)}</td>
              <td>{valeur.valeur}</td>
            </tr>
          ))}
        </tbody>
      </table>
      <PaginationSiLongue libelle={t("exposition.denominateurs.resultats")} liste={pages} />
    </>
  );
}

/**
 * Dénominateurs d'une installation sur une période (ST-03 bis, règle 4, CA-3) : patients-jours et, par type désigné,
 * jours-exposition ou nombre d'expositions ; ce sont les dénominateurs des taux de ST-08.
 */
export function PageDenominateurs() {
  const { t } = useTranslation();
  const parametres = useParametresExposition();
  const installations = useInstallationsExposition().data ?? [];
  const [demande, setDemande] = useState<DemandeDenominateurs | null>(null);
  const denominateurs = useDenominateurs(demande);
  const soumettre = (evenement: SyntheticEvent<HTMLFormElement>) => {
    evenement.preventDefault();
    const donnees = new FormData(evenement.currentTarget);
    setDemande({ installationId: valeurDuChamp(donnees, "installationId"), debut: valeurDuChamp(donnees, "debut"),
      fin: valeurDuChamp(donnees, "fin") });
  };
  return (
    <main>
      <h1>{t("exposition.denominateurs.titre")}</h1>
      <p>{t("exposition.denominateurs.explication")}</p>
      <form onSubmit={soumettre} noValidate aria-label={t("exposition.denominateurs.formulaire")}>
        <ChampSelection libelle={t("exposition.colonne.installation")} nom="installationId" optionVide={t("exposition.choisir")}
          options={installations.map((installation) => ({ valeur: installation.id, libelle: `${installation.code} — ${installation.nom}` }))}
          erreur={denominateurs.error} />
        <ChampFormulaire libelle={t("exposition.denominateurs.debut")} nom="debut" type="date" erreur={denominateurs.error} />
        <ChampFormulaire libelle={t("exposition.denominateurs.fin")} nom="fin" type="date" erreur={denominateurs.error} />
        <button type="submit">{t("exposition.denominateurs.calculer")}</button>
      </form>
      {denominateurs.isError && <AlerteErreur erreur={denominateurs.error} />}
      {parametres.isError && <AlerteErreur erreur={parametres.error} />}
      {denominateurs.isFetching && <p role="status">{t("commun.chargement")}</p>}
      {denominateurs.data !== undefined && parametres.data !== undefined
        && <Resultats denominateurs={denominateurs.data} parametres={parametres.data} />}
    </main>
  );
}

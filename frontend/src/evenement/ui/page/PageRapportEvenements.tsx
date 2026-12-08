import { useState, type SyntheticEvent } from "react";
import { useTranslation } from "react-i18next";
import { libelleTraduit } from "../../../commun/domaine/regle/libelleTraduit";
import { ErreurApi } from "../../../commun/domaine/erreur/ErreursApi";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { ChampFormulaire, valeurDuChamp } from "../../../commun/ui/composant/ChampFormulaire";
import { ChampSelection } from "../../../commun/ui/composant/ChampSelection";
import { Pagination } from "../../../commun/ui/composant/Pagination";
import { useFormulairesSaisie, useInstallationsEvenement, useRapportEvenements } from "../../application/cas-utilisation/useEvenements";
import type { CriteresRapport, FormulaireSaisie, InstallationEvenement } from "../../domaine/modele/Evenement";
import { champsDeListe } from "../../domaine/regle/libelleEvenement";
import { TableauDetailRapport, TableauRepartition } from "../composant/TableauRapportEvenements";

function ErreurRapport({ erreur }: { readonly erreur: Error }) {
  const { t } = useTranslation();
  const champs = erreur instanceof ErreurApi ? erreur.erreurs : [];
  return (
    <>
      <AlerteErreur erreur={erreur} />
      {champs.length > 0 && <ul>{champs.map((champ) => <li key={champ.champ}>{t(`commun.erreur.${champ.code}`)}</li>)}</ul>}
    </>
  );
}

function Rapport({ criteres, formulaire, installations, onPage }: { readonly criteres: CriteresRapport;
  readonly formulaire: FormulaireSaisie | undefined; readonly installations: readonly InstallationEvenement[]; readonly onPage: (page: number) => void }) {
  const { t } = useTranslation();
  const rapport = useRapportEvenements(criteres);
  const champ = champsDeListe(formulaire).find((candidat) => candidat.code === criteres.champ);
  if (rapport.isPending) return <p role="status">{t("commun.chargement")}</p>;
  if (rapport.isError) return <ErreurRapport erreur={rapport.error} />;
  return (
    <section aria-labelledby="titre-rapport-evenements">
      <h2 id="titre-rapport-evenements">{t("evenement.rapport.resultat")}</h2>
      <p role="status">{t("evenement.rapport.total", { count: rapport.data.total })}</p>
      {rapport.data.total > 0 && (
        <>
          <TableauRepartition repartition={rapport.data.repartition} champ={champ} />
          <TableauDetailRapport elements={rapport.data.elements} champ={champ} installations={installations} />
          <Pagination libelle={t("evenement.rapport.titre")} page={rapport.data.page} totalPages={rapport.data.totalPages} onChanger={onPage} />
        </>
      )}
    </section>
  );
}

interface ProprietesCriteres {
  readonly formulaires: readonly FormulaireSaisie[];
  readonly installations: readonly InstallationEvenement[];
  readonly onProduire: (criteres: CriteresRapport) => void;
}

/** Critères du rapport : le champ de répartition dépend du formulaire choisi (champs de liste seulement). */
function CriteresRapportEvenements({ formulaires, installations, onProduire }: ProprietesCriteres) {
  const { t, i18n } = useTranslation();
  const [formulaireId, setFormulaireId] = useState("");
  const formulaire = formulaires.find((candidat) => candidat.id === formulaireId);
  const produire = (evenement: SyntheticEvent<HTMLFormElement>) => {
    evenement.preventDefault();
    const donnees = new FormData(evenement.currentTarget);
    onProduire({ formulaireId, champ: valeurDuChamp(donnees, "champ"), installationId: valeurDuChamp(donnees, "installationId"),
      debut: valeurDuChamp(donnees, "debut"), fin: valeurDuChamp(donnees, "fin"), page: 1 });
  };
  return (
    <form onSubmit={produire} noValidate aria-label={t("evenement.rapport.criteres")}>
      <div className="champ">
        <label htmlFor="rapport-formulaire">{t("evenement.rapport.formulaire")}</label>
        <select id="rapport-formulaire" name="formulaireId" value={formulaireId} onChange={(changement) => { setFormulaireId(changement.target.value); }}>
          <option value="">{t("evenement.rapport.choisir")}</option>
          {formulaires.map((candidat) => (
            <option key={candidat.id} value={candidat.id}>{libelleTraduit(candidat.libelles, i18n.language, candidat.code)}</option>
          ))}
        </select>
      </div>
      <ChampSelection key={formulaireId} libelle={t("evenement.rapport.champ")} nom="champ" optionVide={t("evenement.rapport.choisir")}
        options={champsDeListe(formulaire).map((champ) => ({ valeur: champ.code, libelle: libelleTraduit(champ.libelles, i18n.language, champ.code) }))}
        erreur={undefined} />
      <ChampSelection libelle={t("evenement.rapport.installation")} nom="installationId" optionVide={t("evenement.rapport.choisir")}
        options={installations.map((installation) => ({ valeur: installation.id, libelle: `${installation.code} — ${installation.nom}` }))}
        erreur={undefined} />
      <ChampFormulaire libelle={t("evenement.rapport.debut")} nom="debut" type="date" erreur={undefined} />
      <ChampFormulaire libelle={t("evenement.rapport.fin")} nom="fin" type="date" erreur={undefined} />
      <button type="submit">{t("evenement.rapport.produire")}</button>
    </form>
  );
}

const estIncomplet = (criteres: CriteresRapport) => criteres.formulaireId === "" || criteres.champ === "" || criteres.installationId === "";

/**
 * Rapport des événements cliniques (ST-19, A.4.12, A.1.2.7, UI-69) : un formulaire publié par l'organisation (ex. complication DACD),
 * réparti par un de ses champs de liste (ex. colectomie, décès), pour une installation et une période ; détail paginé par le serveur.
 */
export function PageRapportEvenements() {
  const { t } = useTranslation();
  const formulaires = useFormulairesSaisie();
  const installations = useInstallationsEvenement();
  const [criteres, setCriteres] = useState<CriteresRapport | null>(null);
  const listeFormulaires = formulaires.data ?? [];
  const listeInstallations = installations.data ?? [];
  return (
    <main>
      <h1>{t("evenement.rapport.titre")}</h1>
      <p>{t("evenement.rapport.explication")}</p>
      {formulaires.isError && <AlerteErreur erreur={formulaires.error} />}
      <CriteresRapportEvenements formulaires={listeFormulaires} installations={listeInstallations} onProduire={setCriteres} />
      {criteres !== null && estIncomplet(criteres) && <p role="alert">{t("evenement.rapport.incomplet")}</p>}
      {criteres !== null && !estIncomplet(criteres) && (
        <Rapport criteres={criteres} formulaire={listeFormulaires.find((candidat) => candidat.id === criteres.formulaireId)}
          installations={listeInstallations} onPage={(page) => { setCriteres({ ...criteres, page }); }} />
      )}
    </main>
  );
}

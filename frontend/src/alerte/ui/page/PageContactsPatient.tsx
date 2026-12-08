import { useState, type SyntheticEvent } from "react";
import { useTranslation } from "react-i18next";
import { Link, useParams } from "react-router";
import { ErreurApi } from "../../../commun/domaine/erreur/ErreursApi";
import { decouper } from "../../../commun/domaine/regle/pagination";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { ChampFormulaire, valeurDuChamp } from "../../../commun/ui/composant/ChampFormulaire";
import { Pagination } from "../../../commun/ui/composant/Pagination";
import { useContacts, useParametresAlerte } from "../../application/cas-utilisation/useLecturesAlerte";
import type { ParametresAlerte, RechercheContacts } from "../../domaine/modele/Alerte";
import { TableauContacts } from "../composant/TableauContacts";
import { ModaleSuiviContacts } from "../modale/ModaleSuiviContacts";

/** Refus de la recherche : chaque critère refusé est expliqué, la période étant un critère composé (WCAG 3.3.1). */
function ErreurRecherche({ erreur }: { readonly erreur: Error }) {
  const { t } = useTranslation();
  const champs = erreur instanceof ErreurApi ? erreur.erreurs : [];
  return (
    <>
      <AlerteErreur erreur={erreur} />
      {champs.length > 0 && <ul>{champs.map((champ) => <li key={champ.champ}>{t(`commun.erreur.${champ.code}`)}</li>)}</ul>}
    </>
  );
}

interface ProprietesResultats {
  readonly patient: string;
  readonly recherche: RechercheContacts;
  readonly parametres: ParametresAlerte;
}

/** Contacts trouvés, paginés côté client (la liste est bornée côté serveur) ; la sélection ouvre la mise sous suivi. */
function Resultats({ patient, recherche, parametres }: ProprietesResultats) {
  const { t } = useTranslation();
  const contacts = useContacts(patient, recherche);
  const [page, setPage] = useState(1);
  const [choisis, setChoisis] = useState<ReadonlySet<string>>(new Set());
  const [estOuverte, setEstOuverte] = useState(false);
  const [crees, setCrees] = useState<number | null>(null);
  if (contacts.isPending) return <p role="status">{t("commun.chargement")}</p>;
  if (contacts.isError) return <ErreurRecherche erreur={contacts.error} />;
  if (contacts.data.length === 0) return <p role="status">{t("alerte.contact.aucun")}</p>;
  const decoupe = decouper(contacts.data, page);
  const basculer = (choisi: string) => {
    const suivants = new Set(choisis);
    if (!suivants.delete(choisi)) suivants.add(choisi);
    setChoisis(suivants);
  };
  const terminer = (nombre: number) => {
    setCrees(nombre);
    setChoisis(new Set());
    setEstOuverte(false);
  };
  return (
    <>
      <p role="status">{crees === null ? t("alerte.contact.trouves", { count: contacts.data.length })
        : t("alerte.contact.suivisCrees", { count: crees })}</p>
      <button type="button" disabled={choisis.size === 0} onClick={() => setEstOuverte(true)}>
        {t("alerte.contact.mettreSousSuivi", { count: choisis.size })}
      </button>
      <TableauContacts contacts={decoupe.visibles} choisis={choisis} onBasculer={basculer} />
      <Pagination libelle={t("alerte.contact.titre")} page={decoupe.page} totalPages={decoupe.totalPages} onChanger={setPage} />
      {estOuverte && <ModaleSuiviContacts patients={[...choisis]} parametres={parametres} onSuivis={terminer}
        onFermer={() => setEstOuverte(false)} />}
    </>
  );
}

/** Contacts d'un patient index (ST-17, UI-60) : période et durée minimale, puis mise sous suivi des contacts choisis. */
export function PageContactsPatient() {
  const { t } = useTranslation();
  const { id = "" } = useParams();
  const parametres = useParametresAlerte();
  const [recherche, setRecherche] = useState<RechercheContacts | null>(null);
  const rechercher = (evenement: SyntheticEvent<HTMLFormElement>) => {
    evenement.preventDefault();
    const donnees = new FormData(evenement.currentTarget);
    setRecherche({ debut: valeurDuChamp(donnees, "debut"), fin: valeurDuChamp(donnees, "fin"),
      minutesMinimales: valeurDuChamp(donnees, "minutesMinimales") });
  };
  return (
    <main>
      <h1>{t("alerte.contact.titre")}</h1>
      <p>{t("alerte.contact.explication")}</p>
      <Link to={`/patients/${encodeURIComponent(id)}`}>{t("alerte.contact.retour")}</Link>
      <form onSubmit={rechercher} noValidate aria-label={t("alerte.contact.criteres")}>
        <ChampFormulaire libelle={t("alerte.contact.debut")} nom="debut" type="date" erreur={undefined} />
        <ChampFormulaire libelle={t("alerte.contact.fin")} nom="fin" type="date" erreur={undefined} />
        <ChampFormulaire libelle={t("alerte.contact.minutesMinimales")} nom="minutesMinimales" type="number" erreur={undefined}
          aide={t("alerte.contact.aideMinutes")} />
        <button type="submit">{t("alerte.contact.rechercher")}</button>
      </form>
      {parametres.isError && <AlerteErreur erreur={parametres.error} />}
      {recherche !== null && parametres.data !== undefined && (
        <Resultats key={`${recherche.debut}|${recherche.fin}|${recherche.minutesMinimales}`} patient={id} recherche={recherche}
          parametres={parametres.data} />
      )}
    </main>
  );
}

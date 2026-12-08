import { useId, useState, type SyntheticEvent } from "react";
import { useTranslation } from "react-i18next";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { Pagination } from "../../../commun/ui/composant/Pagination";
import { useRecherchePatients } from "../../application/cas-utilisation/useRecherchePatients";
import type { CriteresRecherche } from "../../domaine/modele/Patient";
import { LONGUEUR_MINIMALE_NOM } from "../../domaine/regle/estRechercheValide";
import { RechercheParIdentifiant } from "../composant/RechercheParIdentifiant";
import { TableauPatients } from "../composant/TableauPatients";

const AUCUN_CRITERE: CriteresRecherche = { nom: "", dateNaissance: "", page: 1 };

function texte(valeur: FormDataEntryValue | null): string {
  return typeof valeur === "string" ? valeur : "";
}

/**
 * Recherche de patients (UI-31), résultats paginés côté serveur. Les critères restent dans l'état de la page, jamais dans l'URL : le nom
 * et la date de naissance finiraient sinon dans l'historique, le journal d'accès du serveur web et le SIEM (ADR 0040, ADR 0042), comme
 * la valeur d'identifiant (EF-025).
 */
export function PageRecherchePatients() {
  const { t } = useTranslation();
  const [criteres, setCriteres] = useState<CriteresRecherche>(AUCUN_CRITERE);
  const resultats = useRecherchePatients(criteres);
  const champNom = useId();
  const champNaissance = useId();
  const nomTropCourt = criteres.nom.trim().length > 0 && criteres.nom.trim().length < LONGUEUR_MINIMALE_NOM;
  const soumettre = (evenement: SyntheticEvent<HTMLFormElement>) => {
    evenement.preventDefault();
    const donnees = new FormData(evenement.currentTarget);
    setCriteres({ nom: texte(donnees.get("nom")), dateNaissance: texte(donnees.get("naissance")), page: 1 });
  };
  const changerPage = (page: number) => setCriteres({ ...criteres, page });
  return (
    <main>
      <h1>{t("patient.recherche.titre")}</h1>
      <form role="search" onSubmit={soumettre}>
        <label htmlFor={champNom}>{t("patient.recherche.nom")}</label>
        <input id={champNom} name="nom" defaultValue={criteres.nom} aria-describedby={nomTropCourt ? `${champNom}-erreur` : undefined} />
        {nomTropCourt && <p id={`${champNom}-erreur`}>{t("patient.recherche.nomTropCourt")}</p>}
        <label htmlFor={champNaissance}>{t("patient.recherche.dateNaissance")}</label>
        <input id={champNaissance} name="naissance" type="date" defaultValue={criteres.dateNaissance} />
        <button type="submit">{t("patient.recherche.lancer")}</button>
      </form>
      {resultats.isError && <AlerteErreur erreur={resultats.error} />}
      {resultats.data?.elements.length === 0 && <p>{t("patient.recherche.aucun")}</p>}
      {resultats.data !== undefined && resultats.data.elements.length > 0 && (
        <>
          <TableauPatients patients={resultats.data.elements} />
          <Pagination libelle={t("patient.recherche.titre")} page={resultats.data.page} totalPages={resultats.data.totalPages} onChanger={changerPage} />
        </>
      )}
      <RechercheParIdentifiant />
    </main>
  );
}

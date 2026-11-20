import { useState, type SyntheticEvent } from "react";
import { useTranslation } from "react-i18next";
import { ErreurApi } from "../../../commun/domaine/erreur/ErreursApi";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { ChampFormulaire, valeurDuChamp } from "../../../commun/ui/composant/ChampFormulaire";
import { ChampSelection } from "../../../commun/ui/composant/ChampSelection";
import { Pagination } from "../../../commun/ui/composant/Pagination";
import { useInstallationsParcours, useListeSejours } from "../../application/cas-utilisation/useSejours";
import type { CriteresSejours, TriSejours } from "../../domaine/modele/Parcours";
import { TableauSejours } from "../composant/TableauSejours";

const TRIS: readonly TriSejours[] = ["-admission", "admission", "-duree", "duree", "specialite", "medecin"];

/** Refus de la recherche : chaque critère refusé est expliqué (période et durées sont des critères composés, WCAG 3.3.1). */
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

function Resultats({ criteres, onPage }: { readonly criteres: CriteresSejours; readonly onPage: (page: number) => void }) {
  const { t } = useTranslation();
  const sejours = useListeSejours(criteres);
  if (sejours.isPending) return <p role="status">{t("commun.chargement")}</p>;
  if (sejours.isError) return <ErreurRecherche erreur={sejours.error} />;
  if (sejours.data.elements.length === 0) return <p role="status">{t("parcours.liste.aucun")}</p>;
  return (
    <>
      <p role="status">{t("parcours.liste.trouves", { count: sejours.data.total })}</p>
      <TableauSejours sejours={sejours.data.elements} />
      <Pagination page={sejours.data.page} totalPages={sejours.data.totalPages} onChanger={onPage} />
    </>
  );
}

/** Séjours d'une installation (ST-16 a, UI-62) : période d'admission, spécialité, médecin, durée, tri ; pagination serveur. */
export function PageSejours() {
  const { t } = useTranslation();
  const installations = useInstallationsParcours();
  const [criteres, setCriteres] = useState<CriteresSejours | null>(null);
  const rechercher = (evenement: SyntheticEvent<HTMLFormElement>) => {
    evenement.preventDefault();
    const donnees = new FormData(evenement.currentTarget);
    const tri = TRIS.find((valeur) => valeur === valeurDuChamp(donnees, "tri")) ?? "-admission";
    setCriteres({ installationId: valeurDuChamp(donnees, "installationId"), debut: valeurDuChamp(donnees, "debut"),
      fin: valeurDuChamp(donnees, "fin"), specialite: valeurDuChamp(donnees, "specialite"), medecin: valeurDuChamp(donnees, "medecin"),
      dureeMin: valeurDuChamp(donnees, "dureeMin"), dureeMax: valeurDuChamp(donnees, "dureeMax"), tri, page: 1 });
  };
  return (
    <main>
      <h1>{t("parcours.liste.titre")}</h1>
      <p>{t("parcours.liste.explication")}</p>
      {installations.isError && <AlerteErreur erreur={installations.error} />}
      <form onSubmit={rechercher} noValidate aria-label={t("parcours.liste.criteres")}>
        <ChampSelection libelle={t("parcours.liste.installation")} nom="installationId" optionVide={t("parcours.liste.choisir")}
          options={(installations.data ?? []).map((installation) => ({ valeur: installation.id, libelle: `${installation.code} — ${installation.nom}` }))}
          erreur={undefined} />
        <ChampFormulaire libelle={t("parcours.liste.debut")} nom="debut" type="date" erreur={undefined} />
        <ChampFormulaire libelle={t("parcours.liste.fin")} nom="fin" type="date" erreur={undefined} />
        <ChampFormulaire libelle={t("parcours.liste.specialite")} nom="specialite" erreur={undefined} aide={t("parcours.liste.aideCode")} />
        <ChampFormulaire libelle={t("parcours.liste.medecin")} nom="medecin" erreur={undefined} aide={t("parcours.liste.aideCode")} />
        <ChampFormulaire libelle={t("parcours.liste.dureeMin")} nom="dureeMin" type="number" erreur={undefined} />
        <ChampFormulaire libelle={t("parcours.liste.dureeMax")} nom="dureeMax" type="number" erreur={undefined} />
        <ChampSelection libelle={t("parcours.liste.tri")} nom="tri" valeurInitiale="-admission" erreur={undefined}
          options={TRIS.map((tri) => ({ valeur: tri, libelle: t(`parcours.liste.tris.${tri}`) }))} />
        <button type="submit">{t("parcours.liste.afficher")}</button>
      </form>
      {criteres !== null && criteres.installationId === "" && <p role="alert">{t("parcours.liste.installationRequise")}</p>}
      {criteres !== null && criteres.installationId !== "" && (
        <Resultats criteres={criteres} onPage={(page) => { setCriteres({ ...criteres, page }); }} />
      )}
    </main>
  );
}

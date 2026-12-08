import { useState, type SyntheticEvent } from "react";
import { useTranslation } from "react-i18next";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { ChampFormulaire, valeurDuChamp } from "../../../commun/ui/composant/ChampFormulaire";
import { ChampSelection } from "../../../commun/ui/composant/ChampSelection";
import { Pagination } from "../../../commun/ui/composant/Pagination";
import {
  useAgentsMortalite, useInstallationsMortalite, useProgrammesMortalite, useRapportMortalite,
} from "../../application/cas-utilisation/useMortalite";
import type { CriteresRapportMortalite, InstallationMortalite, RapportMortalite } from "../../domaine/modele/Mortalite";
import { libelleInstallation } from "../../domaine/regle/libelleMortalite";
import { TableauRapportMortalite, TotauxRapportMortalite } from "../composant/TableauRapportMortalite";

interface ProprietesResultat {
  readonly rapport: RapportMortalite;
  readonly installations: readonly InstallationMortalite[];
  readonly onPage: (page: number) => void;
}

function Resultat({ rapport, installations, onPage }: ProprietesResultat) {
  const { t } = useTranslation();
  const agents = useAgentsMortalite().data ?? [];
  const programmes = useProgrammesMortalite().data ?? [];
  return (
    <section aria-labelledby="titre-rapport-mortalite">
      <h2 id="titre-rapport-mortalite">{t("mortalite.rapport.resultat")}</h2>
      <TotauxRapportMortalite totaux={rapport.totaux} />
      {rapport.elements.length === 0 ? <p role="status">{t("mortalite.rapport.vide")}</p> : (
        <>
          <TableauRapportMortalite lignes={rapport.elements} installations={installations} agents={agents} programmes={programmes} />
          <Pagination libelle={t("mortalite.rapport.titre")} page={rapport.page} totalPages={rapport.totalPages} onChanger={onPage} />
        </>
      )}
    </section>
  );
}

interface ProprietesCriteres {
  readonly installations: readonly InstallationMortalite[];
  readonly erreur: Error | null;
  readonly onAfficher: (criteres: CriteresRapportMortalite) => void;
}

/** Critères : période (366 jours au plus) et installation facultative ; les refus du serveur sont affichés sur leur champ. */
function CriteresMortalite({ installations, erreur, onAfficher }: ProprietesCriteres) {
  const { t } = useTranslation();
  const afficher = (evenement: SyntheticEvent<HTMLFormElement>) => {
    evenement.preventDefault();
    const donnees = new FormData(evenement.currentTarget);
    onAfficher({ debut: valeurDuChamp(donnees, "debut"), fin: valeurDuChamp(donnees, "fin"),
      installationId: valeurDuChamp(donnees, "installationId"), page: 1 });
  };
  return (
    <form onSubmit={afficher} noValidate aria-label={t("mortalite.rapport.criteres")}>
      <ChampFormulaire libelle={t("mortalite.rapport.debut")} nom="debut" type="date" erreur={erreur} />
      <ChampFormulaire libelle={t("mortalite.rapport.fin")} nom="fin" type="date" erreur={erreur} />
      <ChampSelection libelle={t("mortalite.champ.installation")} nom="installationId" optionVide={t("mortalite.rapport.toutes")}
        options={installations.map((installation) => ({ valeur: installation.id, libelle: libelleInstallation(installations, installation.id) }))}
        erreur={erreur} />
      <button type="submit">{t("mortalite.rapport.afficher")}</button>
    </form>
  );
}

/**
 * Rapport de mortalité (ST-22, A.4.6, A.4.8, UI-71) : période et installation facultative ; totaux de la période, puis décès paginés
 * par le serveur avec cause, statut de porteur et diagnostic des 30 jours, sans nom de patient.
 */
export function PageRapportMortalite() {
  const { t } = useTranslation();
  const installations = useInstallationsMortalite();
  const [criteres, setCriteres] = useState<CriteresRapportMortalite | null>(null);
  const rapport = useRapportMortalite(criteres);
  const liste = installations.data ?? [];
  return (
    <main>
      <h1>{t("mortalite.rapport.titre")}</h1>
      <p>{t("mortalite.rapport.explication")}</p>
      {installations.isError && <AlerteErreur erreur={installations.error} />}
      <CriteresMortalite installations={liste} erreur={rapport.error} onAfficher={setCriteres} />
      {criteres !== null && rapport.isPending && <p role="status">{t("commun.chargement")}</p>}
      {rapport.isError && <AlerteErreur erreur={rapport.error} />}
      {rapport.isSuccess && criteres !== null && (
        <Resultat rapport={rapport.data} installations={liste} onPage={(page) => { setCriteres({ ...criteres, page }); }} />
      )}
    </main>
  );
}

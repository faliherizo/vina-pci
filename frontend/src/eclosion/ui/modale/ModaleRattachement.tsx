import { useState, type SyntheticEvent } from "react";
import { useTranslation } from "react-i18next";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { ChampFormulaire, valeurDuChamp } from "../../../commun/ui/composant/ChampFormulaire";
import { ChampSelection } from "../../../commun/ui/composant/ChampSelection";
import { ModaleDialogue } from "../../../commun/ui/composant/ModaleDialogue";
import { Pagination } from "../../../commun/ui/composant/Pagination";
import { useRattacherCas } from "../../application/cas-utilisation/useCommandesEclosion";
import { useCasCandidats } from "../../application/cas-utilisation/useLecturesEclosion";
import type { DetailEclosion, InstallationEclosion, ParametresEclosion } from "../../domaine/modele/Eclosion";
import { libelleValeur } from "../../domaine/regle/libelleValeur";
import { codeInstallation } from "../../domaine/regle/optionsEclosion";

interface Proprietes {
  readonly detail: DetailEclosion;
  readonly parametres: ParametresEclosion;
  readonly installations: readonly InstallationEclosion[];
  readonly onFermer: () => void;
}

/**
 * Rattachement d'un cas (règle 2, CA-2) : cas de surveillance paginés, ceux déjà rattachés exclus ; la justification est
 * obligatoire. Le serveur vérifie que le cas est dans la portée (404 sinon).
 */
export function ModaleRattachement({ detail, parametres, installations, onFermer }: Proprietes) {
  const { t, i18n } = useTranslation();
  const [page, setPage] = useState(1);
  const candidats = useCasCandidats(page);
  const rattachement = useRattacherCas(detail.eclosion.id);
  const dejaRattaches = new Set(detail.cas.map((cas) => cas.casId));
  const options = (candidats.data?.elements ?? []).filter((cas) => !dejaRattaches.has(cas.id)).map((cas) => ({ valeur: cas.id,
    libelle: t("eclosion.rattachement.candidat", { debut: cas.debut, programme: libelleValeur(parametres.programmes, cas.programmeId,
      i18n.language), installation: codeInstallation(installations, cas.installationId) }) }));
  const soumettre = (evenement: SyntheticEvent<HTMLFormElement>) => {
    evenement.preventDefault();
    const donnees = new FormData(evenement.currentTarget);
    rattachement.mutate({ casId: valeurDuChamp(donnees, "casId"), justification: valeurDuChamp(donnees, "justification") },
      { onSuccess: onFermer });
  };
  return (
    <ModaleDialogue titre={t("eclosion.rattachement.titre")} onFermer={onFermer}>
      {rattachement.isError && <AlerteErreur erreur={rattachement.error} />}
      {candidats.isError && <AlerteErreur erreur={candidats.error} />}
      <form onSubmit={soumettre} noValidate>
        <ChampSelection key={page} libelle={t("eclosion.rattachement.cas")} nom="casId" optionVide={t("eclosion.choisir")}
          options={options} erreur={rattachement.error} />
        {candidats.data !== undefined && <Pagination libelle={t("eclosion.rattachement.candidats")} page={candidats.data.page} totalPages={candidats.data.totalPages} onChanger={setPage} />}
        <ChampFormulaire libelle={t("eclosion.rattachement.justification")} nom="justification" erreur={rattachement.error} />
        <button type="submit" disabled={rattachement.isPending}>{t("eclosion.rattachement.enregistrer")}</button>
      </form>
    </ModaleDialogue>
  );
}

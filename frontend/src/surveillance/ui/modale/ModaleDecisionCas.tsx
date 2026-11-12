import type { SyntheticEvent } from "react";
import { useTranslation } from "react-i18next";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { valeurDuChamp } from "../../../commun/ui/composant/ChampFormulaire";
import { ChampSelection } from "../../../commun/ui/composant/ChampSelection";
import { ModaleDialogue } from "../../../commun/ui/composant/ModaleDialogue";
import { useDeciderCas } from "../../application/cas-utilisation/useCommandesSurveillance";
import { useDetailCas } from "../../application/cas-utilisation/useLecturesSurveillance";
import type { DetailCas, ParametresSurveillance } from "../../domaine/modele/Surveillance";
import { arriveesPossibles, etatCourant, libelleValeur } from "../../domaine/regle/workflow";

interface ProprietesDetail {
  readonly detail: DetailCas;
  readonly parametres: ParametresSurveillance;
  readonly onFermer: () => void;
}

/** Historique des décisions, de la plus ancienne à la plus récente (CA-8). */
function Historique({ detail, parametres }: Omit<ProprietesDetail, "onFermer">) {
  const { t, i18n } = useTranslation();
  const moment = new Intl.DateTimeFormat(i18n.language, { dateStyle: "short", timeStyle: "short" });
  const libelle = (id: string) => libelleValeur(parametres.etats, id, i18n.language);
  return (
    <section aria-labelledby="titre-historique">
      <h3 id="titre-historique">{t("surveillance.cas.decision.historique")}</h3>
      {detail.decisions.length === 0 ? <p>{t("surveillance.cas.decision.aucune")}</p> : (
        <ol>
          {detail.decisions.map((decision) => (
            <li key={decision.id}>
              {t("surveillance.cas.decision.ligne", { depart: libelle(decision.departId), arrivee: libelle(decision.arriveeId),
                motif: libelleValeur(parametres.motifs, decision.motifId, i18n.language), auteur: decision.auteur,
                le: moment.format(new Date(decision.decideLe)) })}
              {decision.numeroVersion !== null && t("surveillance.cas.decision.version", { numero: decision.numeroVersion })}
            </li>
          ))}
        </ol>
      )}
    </section>
  );
}

/** Décision : seules les arrivées permises depuis l'état courant et les motifs en vigueur sont proposés (règles 2 et 5). */
function FormulaireDecision({ detail, parametres, onFermer }: ProprietesDetail) {
  const { t, i18n } = useTranslation();
  const decision = useDeciderCas(detail.cas);
  const arrivees = arriveesPossibles(detail.cas, parametres.workflow);
  const soumettre = (evenement: SyntheticEvent<HTMLFormElement>) => {
    evenement.preventDefault();
    const donnees = new FormData(evenement.currentTarget);
    decision.mutate({ etatId: valeurDuChamp(donnees, "etatId"), motifId: valeurDuChamp(donnees, "motifId") }, { onSuccess: onFermer });
  };
  if (parametres.workflow.etatInitialId === null) return <p>{t("surveillance.cas.decision.workflowAbsent")}</p>;
  if (arrivees.length === 0) return <p>{t("surveillance.cas.decision.aucuneTransition")}</p>;
  return (
    <>
      {decision.isError && <AlerteErreur erreur={decision.error} />}
      <form onSubmit={soumettre} noValidate>
        <ChampSelection libelle={t("surveillance.cas.champ.etat")} nom="etatId" optionVide={t("surveillance.choisir")}
          options={arrivees.map((arrivee) => ({ valeur: arrivee, libelle: libelleValeur(parametres.etats, arrivee, i18n.language) }))}
          erreur={decision.error} />
        <ChampSelection libelle={t("surveillance.cas.champ.motif")} nom="motifId" optionVide={t("surveillance.choisir")}
          options={parametres.motifs.filter((motif) => motif.estEnVigueur)
            .map((motif) => ({ valeur: motif.id, libelle: libelleValeur(parametres.motifs, motif.id, i18n.language) }))}
          erreur={decision.error} />
        <button type="submit" disabled={decision.isPending}>{t("surveillance.cas.decision.enregistrer")}</button>
      </form>
    </>
  );
}

interface Proprietes {
  readonly cas: string;
  readonly titre: string;
  readonly parametres: ParametresSurveillance;
  readonly onFermer: () => void;
}

/** Cas ouvert (ST-02, UI-38) : état courant, historique et décision, sur la version fraîchement relue du cas. */
export function ModaleDecisionCas({ cas, titre, parametres, onFermer }: Proprietes) {
  const { t, i18n } = useTranslation();
  const detail = useDetailCas(cas);
  const etat = detail.data === undefined ? null : etatCourant(detail.data.cas, parametres.workflow);
  return (
    <ModaleDialogue titre={titre} onFermer={onFermer}>
      {detail.isPending && <p role="status">{t("commun.chargement")}</p>}
      {detail.isError && <AlerteErreur erreur={detail.error} />}
      {detail.data !== undefined && (
        <>
          <p>{t("surveillance.cas.decision.etatCourant", { etat: etat === null ? t("surveillance.cas.etatInconnu")
            : libelleValeur(parametres.etats, etat, i18n.language) })}</p>
          <Historique detail={detail.data} parametres={parametres} />
          <FormulaireDecision detail={detail.data} parametres={parametres} onFermer={onFermer} />
        </>
      )}
    </ModaleDialogue>
  );
}

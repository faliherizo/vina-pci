import type { SyntheticEvent } from "react";
import { useTranslation } from "react-i18next";
import { libelleTraduit } from "../../../commun/domaine/regle/libelleTraduit";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { valeurDuChamp } from "../../../commun/ui/composant/ChampFormulaire";
import { ChampSelection } from "../../../commun/ui/composant/ChampSelection";
import { ModaleDialogue } from "../../../commun/ui/composant/ModaleDialogue";
import { useDefinirRegles, useDesignerCataloguesWorkflow } from "../../application/cas-utilisation/useCommandesSurveillance";
import type { ParametresSurveillance, Transition } from "../../domaine/modele/Surveillance";
import { libelleValeur } from "../../domaine/regle/workflow";

interface Proprietes {
  readonly parametres: ParametresSurveillance;
}

/** Désignation des catalogues des états et des motifs : changer de catalogue des états efface les règles. */
function FormulaireCatalogues({ parametres }: Proprietes) {
  const { t, i18n } = useTranslation();
  const designation = useDesignerCataloguesWorkflow();
  const options = parametres.catalogues.map((catalogue) => ({ valeur: catalogue.id,
    libelle: `${catalogue.code} — ${libelleTraduit(catalogue.libelles, i18n.language, catalogue.code)}` }));
  const soumettre = (evenement: SyntheticEvent<HTMLFormElement>) => {
    evenement.preventDefault();
    const donnees = new FormData(evenement.currentTarget);
    designation.mutate({ etats: valeurDuChamp(donnees, "catalogueEtatsId") || null,
      motifs: valeurDuChamp(donnees, "catalogueMotifsId") || null });
  };
  return (
    <form onSubmit={soumettre} noValidate aria-labelledby="titre-catalogues-workflow">
      <h3 id="titre-catalogues-workflow">{t("surveillance.workflow.catalogues")}</h3>
      {designation.isError && <AlerteErreur erreur={designation.error} />}
      <ChampSelection libelle={t("surveillance.workflow.catalogueEtats")} nom="catalogueEtatsId" optionVide={t("surveillance.aucun")}
        options={options} valeurInitiale={parametres.workflow.catalogueEtatsId ?? ""} erreur={designation.error} />
      <ChampSelection libelle={t("surveillance.workflow.catalogueMotifs")} nom="catalogueMotifsId" optionVide={t("surveillance.aucun")}
        options={options} valeurInitiale={parametres.workflow.catalogueMotifsId ?? ""} erreur={designation.error} />
      <button type="submit" disabled={designation.isPending}>{t("surveillance.workflow.enregistrerCatalogues")}</button>
    </form>
  );
}

/** État initial et transitions : toutes les paires d'états en vigueur différents, cochées si déjà permises. */
function FormulaireRegles({ parametres, onFermer }: Proprietes & { readonly onFermer: () => void }) {
  const { t, i18n } = useTranslation();
  const regles = useDefinirRegles();
  const etats = parametres.etats.filter((etat) => etat.estEnVigueur);
  const paires: readonly Transition[] = etats.flatMap((depart) => etats.filter((arrivee) => arrivee.id !== depart.id)
    .map((arrivee) => ({ departId: depart.id, arriveeId: arrivee.id })));
  const estPermise = (paire: Transition) => parametres.workflow.transitions
    .some((transition) => transition.departId === paire.departId && transition.arriveeId === paire.arriveeId);
  const soumettre = (evenement: SyntheticEvent<HTMLFormElement>) => {
    evenement.preventDefault();
    const donnees = new FormData(evenement.currentTarget);
    const cochees = new Set(donnees.getAll("transitions").map(String));
    regles.mutate({ etatInitial: valeurDuChamp(donnees, "etatInitialId"),
      transitions: paires.filter((paire) => cochees.has(`${paire.departId}>${paire.arriveeId}`)) }, { onSuccess: onFermer });
  };
  if (etats.length === 0) return <p>{t("surveillance.workflow.aucunEtat")}</p>;
  return (
    <form onSubmit={soumettre} noValidate aria-labelledby="titre-regles-workflow">
      <h3 id="titre-regles-workflow">{t("surveillance.workflow.regles")}</h3>
      {regles.isError && <AlerteErreur erreur={regles.error} />}
      <ChampSelection libelle={t("surveillance.workflow.etatInitial")} nom="etatInitialId" optionVide={t("surveillance.choisir")}
        options={etats.map((etat) => ({ valeur: etat.id, libelle: libelleValeur(etats, etat.id, i18n.language) }))}
        valeurInitiale={parametres.workflow.etatInitialId ?? ""} erreur={regles.error} />
      <fieldset>
        <legend>{t("surveillance.workflow.transitions")}</legend>
        {paires.map((paire) => (
          <label key={`${paire.departId}>${paire.arriveeId}`} className="case">
            <input type="checkbox" name="transitions" value={`${paire.departId}>${paire.arriveeId}`} defaultChecked={estPermise(paire)} />
            {` ${t("surveillance.workflow.transition", { depart: libelleValeur(etats, paire.departId, i18n.language),
              arrivee: libelleValeur(etats, paire.arriveeId, i18n.language) })}`}
          </label>
        ))}
      </fieldset>
      <button type="submit" disabled={regles.isPending}>{t("surveillance.workflow.enregistrerRegles")}</button>
    </form>
  );
}

/** Workflow minimal des cas (ST-02, CA-7, UI-38) : aucun état n'est imposé par le code (ADR 0005). */
export function ModaleWorkflow({ parametres, onFermer }: Proprietes & { readonly onFermer: () => void }) {
  const { t } = useTranslation();
  return (
    <ModaleDialogue titre={t("surveillance.workflow.titre")} onFermer={onFermer}>
      <p>{t("surveillance.workflow.explication")}</p>
      <FormulaireCatalogues parametres={parametres} />
      <FormulaireRegles parametres={parametres} onFermer={onFermer} />
    </ModaleDialogue>
  );
}

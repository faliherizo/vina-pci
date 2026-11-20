import { useState, type SyntheticEvent } from "react";
import { useTranslation } from "react-i18next";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { ChampFormulaire, valeurDuChamp } from "../../../commun/ui/composant/ChampFormulaire";
import { ChampSelection } from "../../../commun/ui/composant/ChampSelection";
import { ModaleDialogue } from "../../../commun/ui/composant/ModaleDialogue";
import { useDefinirExercice, useGenererPeriodes } from "../../application/cas-utilisation/useCommandesAnalytique";
import type { Exercice, PeriodeFinanciere } from "../../domaine/modele/Analytique";
import { STRATEGIES_PERIODES } from "../../domaine/regle/libelleAnalytique";

interface Bornes {
  readonly debut: string;
  readonly fin: string;
}

interface Proprietes {
  /** Exercice dont on corrige les périodes ; absent : nouvel exercice. */
  readonly exercice?: Exercice;
  readonly onFermer: () => void;
}

const PERIODE_VIDE: Bornes = { debut: "", fin: "" };

/** Périodes saisies, dans l'ordre des lignes affichées. */
function periodesSaisies(donnees: FormData, nombre: number): readonly Bornes[] {
  return Array.from({ length: nombre }, (_, rang) => ({ debut: valeurDuChamp(donnees, `periodes[${String(rang)}].debut`),
    fin: valeurDuChamp(donnees, `periodes[${String(rang)}].fin`) }));
}

/** Proposition de découpage (formulaire distinct) : remplace les périodes affichées, sans rien enregistrer. */
function PropositionPeriodes({ onProposees }: { readonly onProposees: (periodes: readonly PeriodeFinanciere[]) => void }) {
  const { t } = useTranslation();
  const generation = useGenererPeriodes();
  const proposer = (evenement: SyntheticEvent<HTMLFormElement>) => {
    evenement.preventDefault();
    const donnees = new FormData(evenement.currentTarget);
    generation.mutate({ strategie: valeurDuChamp(donnees, "strategie"), debut: valeurDuChamp(donnees, "debut") }, { onSuccess: onProposees });
  };
  return (
    <form onSubmit={proposer} noValidate aria-label={t("analytique.calendrier.proposition")}>
      {generation.isError && <AlerteErreur erreur={generation.error} />}
      <ChampSelection libelle={t("analytique.calendrier.strategie")} nom="strategie" erreur={generation.error}
        options={STRATEGIES_PERIODES.map((strategie) => ({ valeur: strategie, libelle: t(`analytique.calendrier.strategies.${strategie}`) }))} />
      <ChampFormulaire libelle={t("analytique.calendrier.premierJour")} nom="debut" type="date" erreur={generation.error} />
      <button type="submit" disabled={generation.isPending}>{t("analytique.calendrier.proposer")}</button>
    </form>
  );
}

/** Périodes de l'exercice, une rangée début / fin chacune, avec ajout et retrait de la dernière. */
function ChampsPeriodes({ periodes, erreur, onChanger }: { readonly periodes: readonly Bornes[]; readonly erreur: unknown;
  readonly onChanger: (periodes: readonly Bornes[]) => void }) {
  const { t } = useTranslation();
  return (
    <fieldset>
      <legend>{t("analytique.calendrier.periodes")}</legend>
      {periodes.map((periode, rang) => (
        <div className="rangee-periode" key={String(rang)}>
          <ChampFormulaire libelle={t("analytique.calendrier.debutPeriode", { numero: rang + 1 })} nom={`periodes[${String(rang)}].debut`}
            type="date" erreur={erreur} valeurInitiale={periode.debut} />
          <ChampFormulaire libelle={t("analytique.calendrier.finPeriode", { numero: rang + 1 })} nom={`periodes[${String(rang)}].fin`}
            type="date" erreur={erreur} valeurInitiale={periode.fin} />
        </div>
      ))}
      <div className="actions">
        <button type="button" onClick={() => { onChanger([...periodes, PERIODE_VIDE]); }}>{t("analytique.calendrier.ajouterPeriode")}</button>
        <button type="button" disabled={periodes.length <= 1} onClick={() => { onChanger(periodes.slice(0, -1)); }}>
          {t("analytique.calendrier.retirerPeriode")}
        </button>
      </div>
    </fieldset>
  );
}

/**
 * Définition d'un exercice financier (ST-16 b, règle 11) : périodes proposées par une méthode de découpage, puis corrigées et
 * enregistrées ; l'API refuse la première période qui chevauche la précédente ou laisse un trou (CA-8).
 */
export function ModaleExercice({ exercice, onFermer }: Proprietes) {
  const { t } = useTranslation();
  const definition = useDefinirExercice();
  const [periodes, setPeriodes] = useState<readonly Bornes[]>(exercice?.periodes ?? [PERIODE_VIDE]);
  const [version, setVersion] = useState(0);
  const proposees = (nouvelles: readonly Bornes[]) => { setPeriodes(nouvelles); setVersion((courante) => courante + 1); };
  const soumettre = (evenement: SyntheticEvent<HTMLFormElement>) => {
    evenement.preventDefault();
    const donnees = new FormData(evenement.currentTarget);
    definition.mutate({ nom: valeurDuChamp(donnees, "nom"), periodes: periodesSaisies(donnees, periodes.length) }, { onSuccess: onFermer });
  };
  const titre = exercice === undefined ? t("analytique.calendrier.nouveau") : t("analytique.calendrier.corriger", { nom: exercice.nom });
  return (
    <ModaleDialogue titre={titre} onFermer={onFermer}>
      <PropositionPeriodes onProposees={proposees} />
      {definition.isError && <AlerteErreur erreur={definition.error} />}
      <form onSubmit={soumettre} noValidate aria-label={titre}>
        <ChampFormulaire libelle={t("analytique.calendrier.nom")} nom="nom" erreur={definition.error} valeurInitiale={exercice?.nom ?? ""}
          aide={t("analytique.calendrier.aideNom")} />
        <ChampsPeriodes key={version} periodes={periodes} erreur={definition.error} onChanger={setPeriodes} />
        <button type="submit" disabled={definition.isPending}>{t("analytique.calendrier.enregistrer")}</button>
      </form>
    </ModaleDialogue>
  );
}

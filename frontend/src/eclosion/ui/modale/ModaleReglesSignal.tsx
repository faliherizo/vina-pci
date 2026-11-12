import { useId, type SyntheticEvent } from "react";
import { useTranslation } from "react-i18next";
import { ErreurApi } from "../../../commun/domaine/erreur/ErreursApi";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { valeurDuChamp } from "../../../commun/ui/composant/ChampFormulaire";
import { ModaleDialogue } from "../../../commun/ui/composant/ModaleDialogue";
import { useDefinirRegles } from "../../application/cas-utilisation/useCommandesEclosion";
import type { ParametresEclosion, RegleSignal } from "../../domaine/modele/Eclosion";
import { libelleValeur } from "../../domaine/regle/libelleValeur";

interface Proprietes {
  readonly parametres: ParametresEclosion;
  readonly onFermer: () => void;
}

/** Une règle par programme en vigueur : un seuil vide n'en crée pas ; les bornes sont vérifiées par le serveur (règle 6). */
function regles(donnees: FormData, programmes: readonly string[]): readonly RegleSignal[] {
  return programmes.filter((programme) => valeurDuChamp(donnees, `seuil-${programme}`) !== "").map((programme) => ({
    programmeId: programme, seuil: Number(valeurDuChamp(donnees, `seuil-${programme}`)),
    fenetreJours: Number(valeurDuChamp(donnees, `fenetre-${programme}`)) }));
}

interface ProprietesRegle {
  readonly programme: string;
  readonly parametres: ParametresEclosion;
  readonly actuelle: RegleSignal | undefined;
}

/** Seuil et fenêtre d'un programme ; la fenêtre proposée par défaut est de 2 jours (« 48 h »). */
function ChampsRegle({ programme, parametres, actuelle }: ProprietesRegle) {
  const { t, i18n } = useTranslation();
  const id = useId();
  return (
    <fieldset>
      <legend>{libelleValeur(parametres.programmes, programme, i18n.language)}</legend>
      <div className="champ">
        <label htmlFor={`${id}-seuil`}>{t("eclosion.signal.seuil")}</label>
        <input id={`${id}-seuil`} name={`seuil-${programme}`} type="number" min={2} max={50} defaultValue={actuelle?.seuil} />
      </div>
      <div className="champ">
        <label htmlFor={`${id}-fenetre`}>{t("eclosion.signal.fenetre")}</label>
        <input id={`${id}-fenetre`} name={`fenetre-${programme}`} type="number" min={1} max={14} defaultValue={actuelle?.fenetreJours ?? 2} />
      </div>
    </fieldset>
  );
}

/** Règles de signal (ST-06, CA-1) : seuil de cas et fenêtre en jours, par programme du catalogue désigné. */
export function ModaleReglesSignal({ parametres, onFermer }: Proprietes) {
  const { t } = useTranslation();
  const id = useId();
  const definition = useDefinirRegles();
  const programmes = parametres.programmes.filter((programme) => programme.estEnVigueur);
  const erreurs = definition.error instanceof ErreurApi ? definition.error.erreurs.map((erreur) => erreur.code) : [];
  const soumettre = (evenement: SyntheticEvent<HTMLFormElement>) => {
    evenement.preventDefault();
    definition.mutate(regles(new FormData(evenement.currentTarget), programmes.map((programme) => programme.id)), { onSuccess: onFermer });
  };
  return (
    <ModaleDialogue titre={t("eclosion.signal.regles")} onFermer={onFermer}>
      <p>{t("eclosion.signal.explication")}</p>
      {definition.isError && <AlerteErreur erreur={definition.error} />}
      {erreurs.length > 0 && <ul id={`${id}-erreurs`}>{erreurs.map((code) => <li key={code} className="erreur-champ">{t(`commun.erreur.${code}`)}</li>)}</ul>}
      {programmes.length === 0 ? <p>{t("eclosion.signal.aucunProgramme")}</p> : (
        <form onSubmit={soumettre} noValidate aria-describedby={erreurs.length > 0 ? `${id}-erreurs` : undefined}>
          {programmes.map((programme) => (
            <ChampsRegle key={programme.id} programme={programme.id} parametres={parametres}
              actuelle={parametres.regles.find((regle) => regle.programmeId === programme.id)} />
          ))}
          <button type="submit" disabled={definition.isPending}>{t("eclosion.signal.enregistrer")}</button>
        </form>
      )}
    </ModaleDialogue>
  );
}

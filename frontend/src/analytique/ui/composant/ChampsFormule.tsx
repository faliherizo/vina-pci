import { useTranslation } from "react-i18next";
import { ErreurApi } from "../../../commun/domaine/erreur/ErreursApi";
import { ChampFormulaire, valeurDuChamp } from "../../../commun/ui/composant/ChampFormulaire";
import { ChampSelection } from "../../../commun/ui/composant/ChampSelection";
import type { Formule, ParametresAnalytique, SaisieFormule } from "../../domaine/modele/Analytique";
import { libelleValeur } from "../../domaine/regle/libelleAnalytique";

interface Proprietes {
  readonly parametres: ParametresAnalytique;
  readonly erreur: unknown;
  /** Formule enregistrée, proposée à la révision. */
  readonly formule?: Formule;
}

/** Saisie d'une formule soumise : les états cochés, les autres champs tels quels (contrôlés par l'API). */
export function saisieFormule(donnees: FormData): SaisieFormule {
  return { programmeId: valeurDuChamp(donnees, "programmeId"), denominateur: valeurDuChamp(donnees, "denominateur"),
    typeExpositionId: valeurDuChamp(donnees, "typeExpositionId"), multiplicateur: valeurDuChamp(donnees, "multiplicateur"),
    etats: donnees.getAll("etats").filter((valeur): valeur is string => typeof valeur === "string") };
}

/**
 * Formule d'un indicateur (ST-08, règle 5) : programme et états des catalogues désignés par la surveillance, dénominateur du code,
 * type d'exposition du tenant, multiplicateur ; aucune formule figée dans le code.
 */
export function ChampsFormule({ parametres, erreur, formule }: Proprietes) {
  const { t, i18n } = useTranslation();
  const enVigueur = (valeurs: ParametresAnalytique["programmes"]) => valeurs.filter((valeur) => valeur.estEnVigueur)
    .map((valeur) => ({ valeur: valeur.id, libelle: libelleValeur(valeurs, valeur.id, i18n.language) }));
  const codeEtats = erreur instanceof ErreurApi ? erreur.erreurDuChamp("etats") : undefined;
  return (
    <>
      <ChampSelection libelle={t("analytique.formule.programme")} nom="programmeId" optionVide={t("analytique.choisir")}
        options={enVigueur(parametres.programmes)} erreur={erreur} {...(formule === undefined ? {} : { valeurInitiale: formule.programmeId })} />
      <fieldset aria-describedby={codeEtats === undefined ? undefined : "etats-erreur"}>
        <legend>{t("analytique.formule.etats")}</legend>
        <p>{t("analytique.formule.etatsAide")}</p>
        {parametres.etats.filter((etat) => etat.estEnVigueur).map((etat) => (
          <label key={etat.id} className="case">
            <input type="checkbox" name="etats" value={etat.id} defaultChecked={formule?.etats.includes(etat.id) ?? false} />
            {libelleValeur(parametres.etats, etat.id, i18n.language)}
          </label>
        ))}
        {codeEtats !== undefined && <p id="etats-erreur" className="erreur-champ">{t(`commun.erreur.${codeEtats}`)}</p>}
      </fieldset>
      <ChampSelection libelle={t("analytique.formule.denominateur")} nom="denominateur" optionVide={t("analytique.choisir")}
        options={[{ valeur: "PATIENTS_JOURS", libelle: t("analytique.denominateur.PATIENTS_JOURS") },
          { valeur: "EXPOSITION", libelle: t("analytique.denominateur.EXPOSITION") }]} erreur={erreur}
        {...(formule === undefined ? {} : { valeurInitiale: formule.denominateur })} />
      <ChampSelection libelle={t("analytique.formule.typeExposition")} nom="typeExpositionId" optionVide={t("analytique.aucun")}
        options={enVigueur(parametres.typesExposition)} erreur={erreur}
        {...(formule?.typeExpositionId == null ? {} : { valeurInitiale: formule.typeExpositionId })} />
      <ChampFormulaire libelle={t("analytique.formule.multiplicateur")} nom="multiplicateur" erreur={erreur}
        aide={t("analytique.formule.multiplicateurAide")} valeurInitiale={formule === undefined ? "1000" : String(formule.multiplicateur)} />
    </>
  );
}

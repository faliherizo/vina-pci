import { useTranslation } from "react-i18next";
import { ErreurApi } from "../../../commun/domaine/erreur/ErreursApi";
import { ChampFormulaire } from "../../../commun/ui/composant/ChampFormulaire";
import { ChampSelection } from "../../../commun/ui/composant/ChampSelection";
import {
  CHAMPS_CSV, CHAMPS_CSV_REQUIS, DESCRIPTION_CSV_PROPOSEE, ENCODAGES_CSV, EVENEMENTS_HL7, SEPARATEURS_CSV,
} from "../../domaine/regle/descriptionCsv";

/** Erreur d'un groupe de champs, annoncée sous sa légende. */
function ErreurGroupe({ erreur, champ, id }: { readonly erreur: unknown; readonly champ: string; readonly id: string }) {
  const { t } = useTranslation();
  const code = erreur instanceof ErreurApi ? erreur.erreurDuChamp(champ) : undefined;
  return code === undefined ? null : <p id={id} className="erreur-champ">{t(`commun.erreur.${code}`)}</p>;
}

/** Colonne de chaque champ du mouvement ; les champs obligatoires le disent dans leur libellé. */
function Colonnes({ erreur }: { readonly erreur: unknown }) {
  const { t } = useTranslation();
  return (
    <fieldset className="champ-formulaire" aria-describedby="aide-colonnes-csv erreur-colonnes-csv">
      <legend>{t("integration.migration.csv.colonnes")}</legend>
      <p id="aide-colonnes-csv">{t("integration.migration.csv.aideColonnes")}</p>
      <ErreurGroupe erreur={erreur} champ="description.colonnes" id="erreur-colonnes-csv" />
      {CHAMPS_CSV.map((champ) => (
        <ChampFormulaire key={champ} nom={`colonne.${champ}`} erreur={null} valeurInitiale={champ.toLowerCase()}
          libelle={t(CHAMPS_CSV_REQUIS.includes(champ) ? "integration.migration.csv.champRequis" : "integration.migration.csv.champ",
            { champ: t(`integration.migration.csv.champs.${champ}`) })} />
      ))}
    </fieldset>
  );
}

/** Valeur du fichier pour chaque événement HL7. */
function Evenements({ erreur }: { readonly erreur: unknown }) {
  const { t } = useTranslation();
  return (
    <fieldset className="champ-formulaire" aria-describedby="aide-evenements-csv erreur-evenements-csv">
      <legend>{t("integration.migration.csv.evenements")}</legend>
      <p id="aide-evenements-csv">{t("integration.migration.csv.aideEvenements")}</p>
      <ErreurGroupe erreur={erreur} champ="description.evenements" id="erreur-evenements-csv" />
      {EVENEMENTS_HL7.map((evenement) => (
        <ChampFormulaire key={evenement} nom={`evenement.${evenement}`} erreur={null}
          valeurInitiale={evenement}
          libelle={t("integration.migration.csv.valeurEvenement", { evenement: t(`integration.migration.csv.evenementsHl7.${evenement}`) })} />
      ))}
    </fieldset>
  );
}

/** Description d'un CSV d'admissions (ST-29) : encodage, séparateur, colonnes, valeurs d'événement et formats de date. */
export function DescriptionFichierCsv({ erreur }: { readonly erreur: unknown }) {
  const { t } = useTranslation();
  return (
    <>
      <ChampSelection libelle={t("integration.migration.csv.encodage")} nom="encodage" erreur={null} valeurInitiale="utf-8"
        options={ENCODAGES_CSV.map((encodage) => ({ valeur: encodage, libelle: t(`integration.migration.csv.encodages.${encodage}`) }))} />
      <ChampSelection libelle={t("integration.migration.csv.separateur")} nom="separateur" erreur={erreur}
        valeurInitiale={DESCRIPTION_CSV_PROPOSEE.separateur} options={Object.entries(SEPARATEURS_CSV).map(([nom, separateur]) =>
          ({ valeur: separateur, libelle: t(`integration.migration.csv.separateurs.${nom}`) }))} />
      <Colonnes erreur={erreur} />
      <Evenements erreur={erreur} />
      <ChampFormulaire libelle={t("integration.migration.csv.formatMoment")} nom="description.formatMoment" erreur={erreur}
        valeurInitiale={DESCRIPTION_CSV_PROPOSEE.formatMoment} aide={t("integration.migration.csv.aideFormat")} />
      <ChampFormulaire libelle={t("integration.migration.csv.formatNaissance")} nom="description.formatNaissance" erreur={erreur}
        valeurInitiale={DESCRIPTION_CSV_PROPOSEE.formatNaissance} />
    </>
  );
}

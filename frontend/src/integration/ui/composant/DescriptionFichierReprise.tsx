import { useTranslation } from "react-i18next";
import { ErreurApi } from "../../../commun/domaine/erreur/ErreursApi";
import { ChampFormulaire } from "../../../commun/ui/composant/ChampFormulaire";
import { ChampSelection } from "../../../commun/ui/composant/ChampSelection";
import { SEPARATEURS_CSV } from "../../domaine/regle/descriptionCsv";
import { CHAMPS_REPRISE, CHAMPS_REPRISE_REQUIS, GABARIT_REPRISE } from "../../domaine/regle/descriptionReprise";

/** Colonne de chaque donnée du portage, proposée sous le nom du gabarit ; les données obligatoires le disent dans leur libellé. */
function ColonnesReprise({ erreur }: { readonly erreur: unknown }) {
  const { t } = useTranslation();
  const code = erreur instanceof ErreurApi ? erreur.erreurDuChamp("description.colonnes") : undefined;
  return (
    <fieldset className="champ-formulaire"
      aria-describedby={code === undefined ? "aide-colonnes-reprise" : "aide-colonnes-reprise erreur-colonnes-reprise"}>
      <legend>{t("integration.reprise.colonnes")}</legend>
      <p id="aide-colonnes-reprise">{t("integration.reprise.aideColonnes")}</p>
      {code !== undefined && <p id="erreur-colonnes-reprise" className="erreur-champ">{t(`commun.erreur.${code}`)}</p>}
      {CHAMPS_REPRISE.map((champ) => (
        <ChampFormulaire key={champ} nom={`colonne.${champ}`} erreur={null} valeurInitiale={GABARIT_REPRISE.colonnes[champ]}
          libelle={t(CHAMPS_REPRISE_REQUIS.includes(champ) ? "integration.reprise.champRequis" : "integration.reprise.champ",
            { champ: t(`integration.reprise.champs.${champ}`) })} />
      ))}
    </fieldset>
  );
}

/** Description d'un fichier qui ne suit pas le gabarit (ST-47, CA-3) : séparateur, colonnes et format des dates. */
export function DescriptionFichierReprise({ erreur }: { readonly erreur: unknown }) {
  const { t } = useTranslation();
  return (
    <>
      <ChampSelection libelle={t("integration.migration.csv.separateur")} nom="description.separateur" erreur={erreur}
        valeurInitiale={GABARIT_REPRISE.separateur} options={Object.entries(SEPARATEURS_CSV).map(([nom, separateur]) =>
          ({ valeur: separateur, libelle: t(`integration.migration.csv.separateurs.${nom}`) }))} />
      <ColonnesReprise erreur={erreur} />
      <ChampFormulaire libelle={t("integration.reprise.formatDate")} nom="description.formatDate" erreur={erreur}
        valeurInitiale={GABARIT_REPRISE.formatDate} aide={t("integration.migration.csv.aideFormat")} />
    </>
  );
}

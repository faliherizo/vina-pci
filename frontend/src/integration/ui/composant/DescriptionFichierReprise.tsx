import { useTranslation } from "react-i18next";
import { ErreurApi } from "../../../commun/domaine/erreur/ErreursApi";
import { ChampFormulaire } from "../../../commun/ui/composant/ChampFormulaire";
import { ChampSelection } from "../../../commun/ui/composant/ChampSelection";
import type { NatureReprise } from "../../domaine/modele/Integration";
import { SEPARATEURS_CSV } from "../../domaine/regle/descriptionCsv";
import { CHAMPS_REPRISE, CHAMPS_REPRISE_REQUIS, GABARITS_REPRISE, colonneDuGabarit } from "../../domaine/regle/descriptionReprise";

interface Proprietes {
  readonly nature: NatureReprise;
  readonly erreur: unknown;
}

/** Colonne de chaque donnée de la nature, proposée sous le nom du gabarit ; les données obligatoires le disent dans leur libellé. */
function ColonnesReprise({ nature, erreur }: Proprietes) {
  const { t } = useTranslation();
  const code = erreur instanceof ErreurApi ? erreur.erreurDuChamp("description.colonnes") : undefined;
  return (
    <fieldset className="champ-formulaire"
      aria-describedby={code === undefined ? "aide-colonnes-reprise" : "aide-colonnes-reprise erreur-colonnes-reprise"}>
      <legend>{t("integration.reprise.colonnes")}</legend>
      <p id="aide-colonnes-reprise">{t("integration.reprise.aideColonnes")}</p>
      {code !== undefined && <p id="erreur-colonnes-reprise" className="erreur-champ">{t(`commun.erreur.${code}`)}</p>}
      {CHAMPS_REPRISE[nature].map((champ) => (
        <ChampFormulaire key={champ} nom={`colonne.${champ}`} erreur={null} valeurInitiale={colonneDuGabarit(nature, champ)}
          libelle={t(CHAMPS_REPRISE_REQUIS[nature].includes(champ) ? "integration.reprise.champRequis" : "integration.reprise.champ",
            { champ: t(`integration.reprise.champs.${champ}`) })} />
      ))}
    </fieldset>
  );
}

/** Description d'un fichier qui ne suit pas le gabarit de sa nature (ST-47, ST-48, CA-3) : séparateur, colonnes et format des dates. */
export function DescriptionFichierReprise({ nature, erreur }: Proprietes) {
  const { t } = useTranslation();
  const gabarit = GABARITS_REPRISE[nature];
  return (
    <>
      <ChampSelection libelle={t("integration.migration.csv.separateur")} nom="description.separateur" erreur={erreur}
        valeurInitiale={gabarit.separateur} options={Object.entries(SEPARATEURS_CSV).map(([nom, separateur]) =>
          ({ valeur: separateur, libelle: t(`integration.migration.csv.separateurs.${nom}`) }))} />
      <ColonnesReprise nature={nature} erreur={erreur} />
      <ChampFormulaire libelle={t("integration.reprise.formatDate")} nom="description.formatDate" erreur={erreur}
        valeurInitiale={gabarit.formatDate} aide={t("integration.migration.csv.aideFormat")} />
    </>
  );
}

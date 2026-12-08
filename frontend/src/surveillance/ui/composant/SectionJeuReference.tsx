import { useTranslation } from "react-i18next";
import { libelleTraduit } from "../../../commun/domaine/regle/libelleTraduit";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { NavigationListe } from "../../../commun/ui/composant/NavigationListe";
import { useListePaginee } from "../../../commun/ui/composant/useListePaginee";
import { useJeuReference } from "../../application/cas-utilisation/useLecturesSurveillance";
import { nombreImportables, type JeuReference } from "../../domaine/modele/Surveillance";

interface Proprietes {
  readonly onImporter: (jeu: JeuReference) => void;
}

function TableauJeu({ jeu }: { readonly jeu: JeuReference }) {
  const { t, i18n } = useTranslation();
  const liste = useListePaginee(jeu.definitions, (definition) =>
    `${definition.code} ${libelleTraduit(definition.libelles, i18n.language, definition.code)}`);
  return (
    <NavigationListe libelle={t("surveillance.jeuReference.tableau")} liste={liste} total={jeu.definitions.length}>
      <table>
        <caption>{t("surveillance.jeuReference.tableau")}</caption>
        <thead>
          <tr>
            <th scope="col">{t("surveillance.champ.code")}</th>
            <th scope="col">{t("surveillance.jeuReference.colonne.definition")}</th>
            <th scope="col">{t("surveillance.colonne.etat")}</th>
            <th scope="col">{t("surveillance.jeuReference.colonne.manquants")}</th>
          </tr>
        </thead>
        <tbody>
          {liste.visibles.map((definition) => (
            <tr key={definition.code}>
              <td>{definition.code}</td>
              <td>{libelleTraduit(definition.libelles, i18n.language, definition.code)}</td>
              <td>{t(`surveillance.jeuReference.etat.${definition.etat}`)}</td>
              <td>{definition.manquants.length === 0 ? "—" : definition.manquants.join(", ")}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </NavigationListe>
  );
}

function ContenuJeu({ jeu, onImporter }: { readonly jeu: JeuReference; readonly onImporter: (jeu: JeuReference) => void }) {
  const { t } = useTranslation();
  const importables = nombreImportables(jeu);
  return (
    <>
      <p>{t("surveillance.jeuReference.revision", { revision: jeu.revision })}</p>
      <TableauJeu jeu={jeu} />
      <button type="button" disabled={importables === 0} onClick={() => onImporter(jeu)}>
        {t("surveillance.jeuReference.importer", { count: importables })}
      </button>
    </>
  );
}

/**
 * Jeu de définitions de référence maintenu par l'éditeur (ST-31, UI-85) : révision, état de chaque définition au regard du tenant,
 * codes manquants ; l'import (confirmé en modale) rédige des brouillons à approuver.
 */
export function SectionJeuReference({ onImporter }: Proprietes) {
  const { t } = useTranslation();
  const jeu = useJeuReference();
  return (
    <section aria-labelledby="titre-jeu-reference">
      <h2 id="titre-jeu-reference">{t("surveillance.jeuReference.titre")}</h2>
      <p>{t("surveillance.jeuReference.explication")}</p>
      {jeu.isPending && <p role="status">{t("commun.chargement")}</p>}
      {jeu.isError && <AlerteErreur erreur={jeu.error} />}
      {jeu.data === null && <p>{t("surveillance.jeuReference.aucun")}</p>}
      {jeu.data && <ContenuJeu jeu={jeu.data} onImporter={onImporter} />}
    </section>
  );
}

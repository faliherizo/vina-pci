import { useTranslation } from "react-i18next";
import { NavigationListe } from "../../../commun/ui/composant/NavigationListe";
import { useListePaginee } from "../../../commun/ui/composant/useListePaginee";
import { libelleTraduit } from "../../../commun/domaine/regle/libelleTraduit";
import type { Definition, ParametresSurveillance } from "../../domaine/modele/Surveillance";
import { brouillon, versionPubliee } from "../../domaine/regle/criteres";

export type ActionDefinition = "version" | "publication" | "simulation";

interface Proprietes {
  readonly definitions: readonly Definition[];
  readonly parametres: ParametresSurveillance;
  readonly onAction: (definition: Definition, action: ActionDefinition) => void;
}

/** Version publiée en vigueur et brouillon en cours d'une définition. */
function EtatVersions({ definition }: { readonly definition: Definition }) {
  const { t } = useTranslation();
  const publiee = versionPubliee(definition);
  const enCours = brouillon(definition);
  const texte = publiee === undefined ? t("surveillance.definitions.aucunePublication")
    : t("surveillance.definitions.publiee", { numero: publiee.numero, effet: publiee.effetDu });
  return <>{enCours === undefined ? texte : `${texte} · ${t("surveillance.definitions.brouillon", { numero: enCours.numero })}`}</>;
}

interface ProprietesLigne {
  readonly definition: Definition;
  readonly programme: string;
  readonly onAction: Proprietes["onAction"];
}

/** Une définition : actions nommant la définition visée ; publier n'est proposé qu'avec un brouillon, simuler qu'avec une version. */
function LigneDefinition({ definition, programme, onAction }: ProprietesLigne) {
  const { t, i18n } = useTranslation();
  const enCours = brouillon(definition);
  const derniere = enCours ?? versionPubliee(definition);
  return (
    <tr>
      <td>{`${definition.code} — ${libelleTraduit(definition.libelles, i18n.language, definition.code)}`}</td>
      <td>{programme}</td>
      <td><EtatVersions definition={definition} /></td>
      <td className="actions">
        <button type="button" onClick={() => onAction(definition, "version")}>{t("surveillance.action.rediger", { code: definition.code })}</button>
        {enCours !== undefined && (
          <button type="button" onClick={() => onAction(definition, "publication")}>{t("surveillance.action.publier", { code: definition.code })}</button>
        )}
        {derniere !== undefined && (
          <button type="button" onClick={() => onAction(definition, "simulation")}>{t("surveillance.action.simuler", { code: definition.code })}</button>
        )}
      </td>
    </tr>
  );
}

/** Définitions du tenant : version publiée, brouillon en cours, actions de rédaction, d'approbation et de simulation. */
export function TableauDefinitions({ definitions, parametres, onAction }: Proprietes) {
  const { t, i18n } = useTranslation();
  const liste = useListePaginee(definitions, (definition) => `${definition.code} ${libelleTraduit(definition.libelles, i18n.language, definition.code)}`);
  const programme = (id: string) => parametres.programmes.find((valeur) => valeur.id === id)?.code ?? id;
  return (
    <NavigationListe libelle={t("surveillance.definitions.titre")} liste={liste} total={definitions.length}>
      <table>
        <caption>{t("surveillance.definitions.titre")}</caption>
        <thead>
          <tr>
            <th scope="col">{t("surveillance.champ.code")}</th>
            <th scope="col">{t("surveillance.champ.programme")}</th>
            <th scope="col">{t("surveillance.colonne.etat")}</th>
            <th scope="col">{t("surveillance.colonne.actions")}</th>
          </tr>
        </thead>
        <tbody>
          {liste.visibles.map((definition) => (
            <LigneDefinition key={definition.id} definition={definition} programme={programme(definition.programmeId)} onAction={onAction} />
          ))}
        </tbody>
      </table>
    </NavigationListe>
  );
}

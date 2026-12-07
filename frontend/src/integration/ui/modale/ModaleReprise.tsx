import { useState, type SyntheticEvent } from "react";
import { useTranslation } from "react-i18next";
import { ErreurApi } from "../../../commun/domaine/erreur/ErreursApi";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { ChampFormulaire, valeurDuChamp } from "../../../commun/ui/composant/ChampFormulaire";
import { ChampSelection } from "../../../commun/ui/composant/ChampSelection";
import { ModaleDialogue } from "../../../commun/ui/composant/ModaleDialogue";
import { useReprendre } from "../../application/cas-utilisation/useCommandesIntegration";
import { useTypesIdentifiant } from "../../application/cas-utilisation/useLecturesIntegration";
import type { NatureReprise, Reprise } from "../../domaine/modele/Integration";
import { ENCODAGES_CSV } from "../../domaine/regle/descriptionCsv";
import { descriptionRepriseSaisie, exigeTypeIdentifiant } from "../../domaine/regle/descriptionReprise";
import { agentsSaisis, depuisParDefaut, filtreAgents } from "../../domaine/regle/porteeReprise";
import { DescriptionFichierReprise } from "../composant/DescriptionFichierReprise";

interface Proprietes {
  readonly nature: NatureReprise;
  readonly onFermer: () => void;
  readonly onReprise: (reprise: Reprise) => void;
}

/** Texte du fichier choisi, décodé dans l'encodage indiqué ; aucun fichier : texte vide (le serveur refuse alors un fichier vide). */
async function lireTexte(champ: Element | RadioNodeList | null, encodage: string): Promise<string> {
  const fichier = champ instanceof HTMLInputElement ? champ.files?.item(0) : null;
  return fichier == null ? "" : new TextDecoder(encodage).decode(await fichier.arrayBuffer());
}

/** Forme du fichier : au gabarit publié, ou décrit par le pilote. */
function ChoixForme({ estDecrit, onChanger }: { readonly estDecrit: boolean; readonly onChanger: (estDecrit: boolean) => void }) {
  const { t } = useTranslation();
  return (
    <fieldset className="champ-formulaire">
      <legend>{t("integration.reprise.forme")}</legend>
      <label className="case">
        <input type="radio" name="forme" checked={!estDecrit} onChange={() => { onChanger(false); }} />
        {` ${t("integration.reprise.formes.gabarit")}`}
      </label>
      <label className="case">
        <input type="radio" name="forme" checked={estDecrit} onChange={() => { onChanger(true); }} />
        {` ${t("integration.reprise.formes.decrit")}`}
      </label>
    </fieldset>
  );
}

/** Portée de la reprise (ST-52) : date « Reprendre depuis » proposée deux ans avant le jour ; codes d'agent pour les portages. */
function ChampsPortee({ nature, erreur }: { readonly nature: NatureReprise; readonly erreur: unknown }) {
  const { t } = useTranslation();
  const [depuis] = useState(() => depuisParDefaut(new Date()));
  return (
    <>
      <ChampFormulaire libelle={t("integration.reprise.depuisSaisie")} aide={t("integration.reprise.aideDepuis")} nom="depuis" type="date"
        valeurInitiale={depuis} erreur={erreur} />
      {filtreAgents(nature) && (
        <ChampFormulaire libelle={t("integration.reprise.agentsSaisie")} aide={t("integration.reprise.aideAgents")} nom="agents"
          erreur={erreur} />
      )}
    </>
  );
}

/** Champ du fichier : son erreur vient du serveur (fichier vide, trop volumineux, colonne absente). */
function ChampFichierReprise({ nature, erreur }: { readonly nature: NatureReprise; readonly erreur: unknown }) {
  const { t } = useTranslation();
  const code = erreur instanceof ErreurApi ? erreur.erreurDuChamp("contenu") : undefined;
  return (
    <div className="champ">
      <label htmlFor="fichier-reprise">{t(`integration.reprise.fichiers.${nature}`)}</label>
      <p id="aide-fichier-reprise">{t("integration.reprise.aideFichier")}</p>
      <input id="fichier-reprise" name="fichier" type="file" accept=".csv,.txt,text/csv,text/plain" aria-invalid={code !== undefined}
        aria-describedby={code === undefined ? "aide-fichier-reprise" : "aide-fichier-reprise erreur-fichier-reprise"} />
      {code !== undefined && <p id="erreur-fichier-reprise" className="erreur-champ">{t(`commun.erreur.${code}`)}</p>}
    </div>
  );
}

/**
 * Reprise d'une nature du système maison — portages (ST-47), précautions (ST-48), cas (ST-49) ou éclosions (ST-50), UI-91 : type d'identifiant
 * du patient (sauf pour les éclosions, qui n'en désignent aucun), système source des codes, portée (ST-52), encodage, fichier au gabarit ou
 * décrit. Le fichier
 * est lu dans le navigateur ; seul son rapport est conservé.
 */
export function ModaleReprise({ nature, onFermer, onReprise }: Proprietes) {
  const { t } = useTranslation();
  const reprise = useReprendre(nature);
  const types = (useTypesIdentifiant().data ?? []).map((code) => ({ valeur: code, libelle: code }));
  const [estDecrit, setEstDecrit] = useState(false);
  const soumettre = async (evenement: SyntheticEvent<HTMLFormElement>) => {
    evenement.preventDefault();
    const donnees = new FormData(evenement.currentTarget);
    const contenu = await lireTexte(evenement.currentTarget.elements.namedItem("fichier"), valeurDuChamp(donnees, "encodage"));
    reprise.mutate({ contenu, typeIdentifiant: valeurDuChamp(donnees, "typeIdentifiant"), systemeSource: valeurDuChamp(donnees, "systemeSource"),
      description: estDecrit ? descriptionRepriseSaisie(donnees, nature) : null,
      depuis: valeurDuChamp(donnees, "depuis") === "" ? null : valeurDuChamp(donnees, "depuis"),
      agents: filtreAgents(nature) ? agentsSaisis(valeurDuChamp(donnees, "agents")) : [] }, { onSuccess: onReprise });
  };
  return (
    <ModaleDialogue titre={t(`integration.reprise.reprendre.${nature}`)} onFermer={onFermer}>
      {reprise.isError && <AlerteErreur erreur={reprise.error} />}
      <form onSubmit={(evenement) => { void soumettre(evenement); }} noValidate>
        {exigeTypeIdentifiant(nature) && (
          <ChampSelection libelle={t("integration.reprise.typeIdentifiant")} nom="typeIdentifiant" optionVide={t("integration.choisir")}
            options={types} erreur={reprise.error} />
        )}
        <ChampFormulaire libelle={t("integration.reprise.systemeSource")} aide={t("integration.reprise.aideSystemeSource")}
          nom="systemeSource" erreur={reprise.error} />
        <ChampsPortee nature={nature} erreur={reprise.error} />
        <ChampSelection libelle={t("integration.migration.csv.encodage")} nom="encodage" erreur={null} valeurInitiale="utf-8"
          options={ENCODAGES_CSV.map((encodage) => ({ valeur: encodage, libelle: t(`integration.migration.csv.encodages.${encodage}`) }))} />
        <ChoixForme estDecrit={estDecrit} onChanger={setEstDecrit} />
        <ChampFichierReprise nature={nature} erreur={reprise.error} />
        {estDecrit && <DescriptionFichierReprise nature={nature} erreur={reprise.error} />}
        <button type="submit" className="principal" disabled={reprise.isPending}>{t("integration.reprise.modale.reprendre")}</button>
      </form>
    </ModaleDialogue>
  );
}

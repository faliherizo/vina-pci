import { useState, type SyntheticEvent } from "react";
import { useTranslation } from "react-i18next";
import { ErreurApi } from "../../../commun/domaine/erreur/ErreursApi";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { ChampSelection } from "../../../commun/ui/composant/ChampSelection";
import { valeurDuChamp } from "../../../commun/ui/composant/ChampFormulaire";
import { Pagination } from "../../../commun/ui/composant/Pagination";
import { useChargerLot } from "../../application/cas-utilisation/useCommandesIntegration";
import { useConnecteurs, useLotsMigration } from "../../application/cas-utilisation/useLecturesIntegration";
import { descriptionSaisie } from "../../domaine/regle/descriptionCsv";
import { DescriptionFichierCsv } from "../composant/DescriptionFichierCsv";
import { RapportLot } from "../composant/RapportLot";
import { TableauLots } from "../composant/TableauLots";

/** Texte du fichier choisi, décodé dans l'encodage indiqué ; aucun fichier : texte vide (le serveur refuse alors un lot vide). */
async function lireTexte(champ: Element | RadioNodeList | null, encodage: string): Promise<string> {
  const fichier = champ instanceof HTMLInputElement ? champ.files?.item(0) : null;
  return fichier == null ? "" : new TextDecoder(encodage).decode(await fichier.arrayBuffer());
}

/** Champ du fichier : son aide dépend du format, son erreur vient du serveur. */
function ChampFichier({ format, erreur }: { readonly format: string; readonly erreur: unknown }) {
  const { t } = useTranslation();
  const code = erreur instanceof ErreurApi ? erreur.erreurDuChamp("contenu") : undefined;
  return (
    <div className="champ">
      <label htmlFor="fichier-lot">{t("integration.migration.fichier")}</label>
      <p id="aide-fichier-lot">{t(format === "CSV" ? "integration.migration.csv.aideFichier" : "integration.migration.aideFichier")}</p>
      <input id="fichier-lot" name="fichier" type="file" accept=".hl7,.txt,.csv,text/plain,text/csv" aria-invalid={code !== undefined}
        aria-describedby={code === undefined ? "aide-fichier-lot" : "aide-fichier-lot erreur-fichier-lot"} />
      {code !== undefined && <p id="erreur-fichier-lot" className="erreur-champ">{t(`commun.erreur.${code}`)}</p>}
    </div>
  );
}

/**
 * Chargement d'un fichier de lot : connecteur actif, format (messages HL7, ST-10 ; CSV d'admissions décrit, ST-29) et fichier, lu dans
 * le navigateur puis transmis.
 */
function ChargementLot() {
  const { t } = useTranslation();
  const connecteurs = useConnecteurs();
  const charger = useChargerLot();
  const [format, setFormat] = useState("HL7");
  const soumettre = async (evenement: SyntheticEvent<HTMLFormElement>) => {
    evenement.preventDefault();
    const donnees = new FormData(evenement.currentTarget);
    const estCsv = format === "CSV";
    const contenu = await lireTexte(evenement.currentTarget.elements.namedItem("fichier"), estCsv ? valeurDuChamp(donnees, "encodage") : "utf-8");
    charger.mutate({ connecteur: valeurDuChamp(donnees, "connecteur"), contenu, csv: estCsv ? descriptionSaisie(donnees) : null });
  };
  return (
    <>
      <form onSubmit={(evenement) => { void soumettre(evenement); }} noValidate aria-label={t("integration.migration.charger")}>
        <ChampSelection libelle={t("integration.migration.connecteur")} nom="connecteur" erreur={charger.error}
          options={(connecteurs.data ?? []).filter((connecteur) => connecteur.estActif).map((connecteur) =>
            ({ valeur: connecteur.code, libelle: `${connecteur.code} — ${connecteur.nom}` }))} />
        <ChoixFormat format={format} onChanger={setFormat} />
        <ChampFichier format={format} erreur={charger.error} />
        {format === "CSV" && <DescriptionFichierCsv erreur={charger.error} />}
        <button type="submit" className="principal" disabled={charger.isPending}>{t("integration.migration.charger")}</button>
      </form>
      {charger.isError && <AlerteErreur erreur={charger.error} />}
      {charger.data !== undefined && <RapportLot lot={charger.data} />}
    </>
  );
}

/** Format du fichier : messages HL7 ou CSV d'admissions (ST-29). */
function ChoixFormat({ format, onChanger }: { readonly format: string; readonly onChanger: (format: string) => void }) {
  const { t } = useTranslation();
  return (
    <div className="champ">
      <label htmlFor="format-lot">{t("integration.migration.format")}</label>
      <select id="format-lot" name="format" value={format} onChange={(evenement) => { onChanger(evenement.currentTarget.value); }}>
        <option value="HL7">{t("integration.migration.formats.HL7")}</option>
        <option value="CSV">{t("integration.migration.formats.CSV")}</option>
      </select>
    </div>
  );
}

/** Migration des données historiques (ST-10, ST-29, UI-59, ADR 0023) : lot HL7 ou CSV rejoué dans la réception courante, rapports conservés. */
export function PageMigration() {
  const { t } = useTranslation();
  const [page, setPage] = useState(1);
  const lots = useLotsMigration(page);
  return (
    <main>
      <h1>{t("integration.migration.titre")}</h1>
      <p>{t("integration.migration.explication")}</p>
      <ChargementLot />
      <section aria-labelledby="titre-historique">
        <h2 id="titre-historique">{t("integration.migration.historique")}</h2>
        {lots.isError && <AlerteErreur erreur={lots.error} />}
        {lots.data?.total === 0 && <p>{t("integration.migration.aucun")}</p>}
        {lots.data !== undefined && lots.data.total > 0 && (
          <>
            <TableauLots lots={lots.data.elements} />
            <Pagination libelle={t("integration.migration.historique")} page={lots.data.page} totalPages={lots.data.totalPages} onChanger={setPage} />
          </>
        )}
      </section>
    </main>
  );
}

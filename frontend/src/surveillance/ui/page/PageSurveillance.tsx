import { useState } from "react";
import { useTranslation } from "react-i18next";
import { libelleTraduit } from "../../../commun/domaine/regle/libelleTraduit";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { useDefinitions, useParametresSurveillance } from "../../application/cas-utilisation/useLecturesSurveillance";
import type { Definition, ParametresSurveillance } from "../../domaine/modele/Surveillance";
import { brouillon, versionPubliee } from "../../domaine/regle/criteres";
import { TableauDefinitions, type ActionDefinition } from "../composant/TableauDefinitions";
import { ModaleNouvelleDefinition } from "../modale/ModaleNouvelleDefinition";
import { ModaleParametresSurveillance } from "../modale/ModaleParametresSurveillance";
import { ModalePublication } from "../modale/ModalePublication";
import { ModaleSimulation } from "../modale/ModaleSimulation";
import { ModaleVersion } from "../modale/ModaleVersion";
import { ModaleWorkflow } from "../modale/ModaleWorkflow";
import { libelleValeur } from "../../domaine/regle/workflow";

type Modale = { readonly nature: "parametres" | "creation" | "workflow" }
  | { readonly nature: ActionDefinition; readonly definition: Definition };

function ModaleOuverte({ modale, parametres, onFermer }: {
  readonly modale: Modale; readonly parametres: ParametresSurveillance; readonly onFermer: () => void;
}) {
  switch (modale.nature) {
    case "parametres":
      return <ModaleParametresSurveillance parametres={parametres} onFermer={onFermer} />;
    case "workflow":
      return <ModaleWorkflow parametres={parametres} onFermer={onFermer} />;
    case "creation":
      return <ModaleNouvelleDefinition parametres={parametres} onFermer={onFermer} />;
    case "version":
      return <ModaleVersion definition={modale.definition} parametres={parametres} onFermer={onFermer} />;
    case "publication":
      return <ModalePublication definition={modale.definition} onFermer={onFermer} />;
    case "simulation": {
      const version = brouillon(modale.definition) ?? versionPubliee(modale.definition);
      return version === undefined ? null : <ModaleSimulation definition={modale.definition} version={version} onFermer={onFermer} />;
    }
  }
}

function Definitions({ parametres, onModale }: { readonly parametres: ParametresSurveillance; readonly onModale: (modale: Modale) => void }) {
  const { t } = useTranslation();
  const definitions = useDefinitions();
  if (definitions.isPending) return <p role="status">{t("commun.chargement")}</p>;
  if (definitions.isError) return <AlerteErreur erreur={definitions.error} />;
  if (definitions.data.length === 0) return <p>{t("surveillance.definitions.aucune")}</p>;
  return <TableauDefinitions definitions={definitions.data} parametres={parametres}
    onAction={(definition, nature) => onModale({ nature, definition })} />;
}

/**
 * Définitions de surveillance (ST-03, UI-37) : programmes du tenant, workflow des cas (ST-02), définitions versionnées,
 * approbation, simulation.
 */
export function PageSurveillance() {
  const { t, i18n } = useTranslation();
  const parametres = useParametresSurveillance();
  const [modale, setModale] = useState<Modale | null>(null);
  const designe = parametres.data?.catalogues.find((catalogue) => catalogue.id === parametres.data.catalogueProgrammesId);
  return (
    <main>
      <h1>{t("surveillance.titre")}</h1>
      <p>{t("surveillance.explication")}</p>
      {parametres.isPending && <p role="status">{t("commun.chargement")}</p>}
      {parametres.isError && <AlerteErreur erreur={parametres.error} />}
      {parametres.data !== undefined && (
        <>
          <section aria-labelledby="titre-programmes">
            <h2 id="titre-programmes">{t("surveillance.parametres.titre")}</h2>
            <p>{designe === undefined ? t("surveillance.parametres.aucun")
              : `${designe.code} — ${libelleTraduit(designe.libelles, i18n.language, designe.code)}`}</p>
            <button type="button" onClick={() => setModale({ nature: "parametres" })}>{t("surveillance.parametres.modifier")}</button>
          </section>
          <section aria-labelledby="titre-workflow">
            <h2 id="titre-workflow">{t("surveillance.workflow.titre")}</h2>
            <p>{parametres.data.workflow.etatInitialId === null ? t("surveillance.workflow.aucun")
              : t("surveillance.workflow.resume", { nombre: parametres.data.workflow.transitions.length,
                initial: libelleValeur(parametres.data.etats, parametres.data.workflow.etatInitialId, i18n.language) })}</p>
            <button type="button" onClick={() => setModale({ nature: "workflow" })}>{t("surveillance.workflow.modifier")}</button>
          </section>
          <section aria-labelledby="titre-definitions">
            <h2 id="titre-definitions">{t("surveillance.definitions.titre")}</h2>
            <button type="button" onClick={() => setModale({ nature: "creation" })}>{t("surveillance.definitions.nouvelle")}</button>
            <Definitions parametres={parametres.data} onModale={setModale} />
          </section>
          {modale !== null && <ModaleOuverte modale={modale} parametres={parametres.data} onFermer={() => setModale(null)} />}
        </>
      )}
    </main>
  );
}

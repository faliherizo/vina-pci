import { useState } from "react";
import { useTranslation } from "react-i18next";
import { useParams } from "react-router";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { useDeces, useInstallationsMortalite } from "../../application/cas-utilisation/useMortalite";
import type { Deces, InstallationMortalite } from "../../domaine/modele/Mortalite";
import { FicheDeces } from "../composant/FicheDeces";
import { ModaleComplementDeces } from "../modale/ModaleComplementDeces";
import { ModaleDeclarationDeces } from "../modale/ModaleDeclarationDeces";
import { ModaleRetraitDeces } from "../modale/ModaleRetraitDeces";

type Modale = "declaration" | "complement" | "retrait";

interface Proprietes {
  /** Permission `mortalite.declarer` : sans elle, ni déclaration, ni complément, ni retrait (le serveur refuse de toute façon). */
  readonly peutDeclarer: boolean;
}

interface ProprietesContenu extends Proprietes {
  readonly deces: Deces | null;
  readonly installations: readonly InstallationMortalite[];
  readonly onOuvrir: (modale: Modale) => void;
}

function ContenuDeces({ deces, installations, peutDeclarer, onOuvrir }: ProprietesContenu) {
  const { t } = useTranslation();
  if (deces === null) {
    return (
      <>
        <p>{t("mortalite.aucun")}</p>
        {peutDeclarer && <button type="button" onClick={() => onOuvrir("declaration")}>{t("mortalite.declarer")}</button>}
      </>
    );
  }
  return (
    <>
      <FicheDeces deces={deces} installations={installations} />
      {peutDeclarer && (
        <div className="actions">
          <button type="button" onClick={() => onOuvrir("complement")}>{t("mortalite.completer")}</button>
          <button type="button" onClick={() => onOuvrir("retrait")}>{t("mortalite.retirer")}</button>
        </div>
      )}
    </>
  );
}

interface ProprietesModales {
  readonly modale: Modale | null;
  readonly patient: string;
  readonly deces: Deces | null | undefined;
  readonly installations: readonly InstallationMortalite[];
  readonly onFermer: () => void;
}

/** La modale ouverte : déclaration sans décès actif ; complément et retrait sur le décès actif. */
function ModalesDeces({ modale, patient, deces, installations, onFermer }: ProprietesModales) {
  if (modale === "declaration") return <ModaleDeclarationDeces patient={patient} installations={installations} onFermer={onFermer} />;
  if (deces == null || modale === null) return null;
  return modale === "complement"
    ? <ModaleComplementDeces patient={patient} deces={deces} onFermer={onFermer} />
    : <ModaleRetraitDeces patient={patient} deces={deces.id} onFermer={onFermer} />;
}

/**
 * Décès du patient (ST-22, règles 1 et 2, CA-1, CA-6 ; ST-34, R-8, R-9), composé dans la fiche patient : déclaration, complément de la
 * cause et de l'imputabilité, retrait, en modales.
 */
export function PageDecesPatient({ peutDeclarer }: Proprietes) {
  const { t } = useTranslation();
  const { id = "" } = useParams();
  const deces = useDeces(id);
  const installations = useInstallationsMortalite().data ?? [];
  const [modale, setModale] = useState<Modale | null>(null);
  return (
    <section aria-labelledby="titre-deces">
      <h3 id="titre-deces">{t("mortalite.titre")}</h3>
      {deces.isPending && <p role="status">{t("commun.chargement")}</p>}
      {deces.isError && <AlerteErreur erreur={deces.error} />}
      {deces.isSuccess && <ContenuDeces deces={deces.data} installations={installations} peutDeclarer={peutDeclarer} onOuvrir={setModale} />}
      <ModalesDeces modale={modale} patient={id} deces={deces.data} installations={installations} onFermer={() => setModale(null)} />
    </section>
  );
}

import { useState } from "react";
import { useTranslation } from "react-i18next";
import { useParams } from "react-router";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { useDeces, useInstallationsMortalite } from "../../application/cas-utilisation/useMortalite";
import type { Deces, InstallationMortalite } from "../../domaine/modele/Mortalite";
import { FicheDeces } from "../composant/FicheDeces";
import { ModaleDeclarationDeces } from "../modale/ModaleDeclarationDeces";
import { ModaleRetraitDeces } from "../modale/ModaleRetraitDeces";

interface Proprietes {
  /** Permission `mortalite.declarer` : sans elle, ni déclaration ni retrait ne sont proposés (le serveur refuse de toute façon). */
  readonly peutDeclarer: boolean;
}

interface ProprietesContenu extends Proprietes {
  readonly deces: Deces | null;
  readonly installations: readonly InstallationMortalite[];
  readonly onOuvrir: (modale: "declaration" | "retrait") => void;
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
      {peutDeclarer && <button type="button" onClick={() => onOuvrir("retrait")}>{t("mortalite.retirer")}</button>}
    </>
  );
}

/** Décès du patient (ST-22, règles 1 et 2, CA-1, CA-6), composé dans la fiche patient : déclaration et retrait en modales. */
export function PageDecesPatient({ peutDeclarer }: Proprietes) {
  const { t } = useTranslation();
  const { id = "" } = useParams();
  const deces = useDeces(id);
  const installations = useInstallationsMortalite().data ?? [];
  const [modale, setModale] = useState<"declaration" | "retrait" | null>(null);
  return (
    <section aria-labelledby="titre-deces">
      <h3 id="titre-deces">{t("mortalite.titre")}</h3>
      {deces.isPending && <p role="status">{t("commun.chargement")}</p>}
      {deces.isError && <AlerteErreur erreur={deces.error} />}
      {deces.isSuccess && <ContenuDeces deces={deces.data} installations={installations} peutDeclarer={peutDeclarer} onOuvrir={setModale} />}
      {modale === "declaration" && <ModaleDeclarationDeces patient={id} installations={installations} onFermer={() => setModale(null)} />}
      {modale === "retrait" && deces.data != null && <ModaleRetraitDeces patient={id} deces={deces.data.id} onFermer={() => setModale(null)} />}
    </section>
  );
}

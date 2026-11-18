import { useState } from "react";
import { useTranslation } from "react-i18next";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { useCreerOffre, useModifierOffre } from "../../application/cas-utilisation/useCommandesPlateforme";
import { useModulesPlateforme, useOffres } from "../../application/cas-utilisation/useLecturesPlateforme";
import type { ModulePlateforme, Offre } from "../../domaine/modele/Locataire";
import { TableauOffres } from "../composant/TableauOffres";
import { ModaleOffre } from "../modale/ModaleOffre";

type Edition = { readonly offre: Offre | null } | null;

interface ProprietesEdition {
  readonly offre: Offre | null;
  readonly modules: readonly ModulePlateforme[];
  readonly onFermer: () => void;
}

/** Création ou modification d'une offre : chaque mutation garde son erreur, oubliée à la fermeture. */
function EditionOffre({ offre, modules, onFermer }: ProprietesEdition) {
  const creer = useCreerOffre();
  const modifier = useModifierOffre(offre?.id ?? "");
  const mutation = offre === null ? creer : modifier;
  return (
    <ModaleOffre offre={offre} modules={modules} erreur={mutation.error} enCours={mutation.isPending} onFermer={onFermer}
      onEnregistrer={(saisie) => {
        if (offre === null) creer.mutate(saisie, { onSuccess: onFermer });
        else modifier.mutate(saisie, { onSuccess: onFermer });
      }} />
  );
}

/** Catalogue des offres de la plateforme (MT-10 b, UI-55) : modules inclus et optionnels, licences nommées, plafond. */
export function PageOffres() {
  const { t } = useTranslation();
  const offres = useOffres();
  const modules = useModulesPlateforme();
  const [edition, setEdition] = useState<Edition>(null);
  return (
    <main>
      <h1>{t("plateforme.offres.titre")}</h1>
      <p>{t("plateforme.offres.explication")}</p>
      <div className="actions">
        <button type="button" className="principal" disabled={modules.data === undefined} onClick={() => { setEdition({ offre: null }); }}>
          {t("plateforme.offres.nouvelle")}</button>
      </div>
      {offres.isPending && <p role="status">{t("commun.chargement")}</p>}
      {offres.isError && <AlerteErreur erreur={offres.error} />}
      {modules.isError && <AlerteErreur erreur={modules.error} />}
      {offres.data?.length === 0 && <p>{t("plateforme.offres.aucune")}</p>}
      {offres.data !== undefined && offres.data.length > 0 && (
        <TableauOffres offres={offres.data} onModifier={(offre) => { setEdition({ offre }); }} />
      )}
      {edition !== null && modules.data !== undefined && (
        <EditionOffre offre={edition.offre} modules={modules.data} onFermer={() => { setEdition(null); }} />
      )}
    </main>
  );
}

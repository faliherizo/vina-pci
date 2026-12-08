import { useState } from "react";
import { useTranslation } from "react-i18next";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { Pagination } from "../../../commun/ui/composant/Pagination";
import { usePublierAvisArret, useRetirerAvisArret } from "../../application/cas-utilisation/useCommandesPlateforme";
import { useAvisArret } from "../../application/cas-utilisation/useLecturesPlateforme";
import type { AvisArret } from "../../domaine/modele/ArretPlanifie";
import { TableauAvisArret } from "../composant/TableauAvisArret";
import { ModaleAvisArret } from "../modale/ModaleAvisArret";
import { ModaleConfirmation } from "../modale/ModaleConfirmation";

/** Publication en modale : l'erreur de la saisie reste affichée jusqu'à la correction ou la fermeture. */
function Publication({ onFermer }: { readonly onFermer: () => void }) {
  const publier = usePublierAvisArret();
  return (
    <ModaleAvisArret erreur={publier.error} enCours={publier.isPending} onFermer={onFermer}
      onPublier={(avis) => { publier.mutate(avis, { onSuccess: onFermer }); }} />
  );
}

/** Retrait confirmé d'un avis ; l'erreur est oubliée à la fermeture. */
function Retrait({ avis, debut, onFermer }: { readonly avis: AvisArret; readonly debut: string; readonly onFermer: () => void }) {
  const { t } = useTranslation();
  const retirer = useRetirerAvisArret();
  const fermer = () => { retirer.reset(); onFermer(); };
  return (
    <ModaleConfirmation titre={t("plateforme.arrets.retirerTitre")} message={t("plateforme.arrets.retirerMessage", { debut })}
      action={t("plateforme.arrets.retirerAction")} erreur={retirer.error} enCours={retirer.isPending}
      onConfirmer={() => { retirer.mutate(avis.id, { onSuccess: fermer }); }} onFermer={fermer} />
  );
}

/** Arrêts planifiés de la plateforme (ST-41, UI-78) : avis publiés, paginés ; publication et retrait en modale. */
export function PageArrets() {
  const { t, i18n } = useTranslation();
  const [page, setPage] = useState(1);
  const [publication, setPublication] = useState(false);
  const [aRetirer, setARetirer] = useState<AvisArret | null>(null);
  const [maintenant] = useState(() => new Date());
  const avis = useAvisArret(page);
  const moment = new Intl.DateTimeFormat(i18n.language, { dateStyle: "medium", timeStyle: "short" });
  return (
    <main>
      <h1>{t("plateforme.arrets.titre")}</h1>
      <p>{t("plateforme.arrets.explication")}</p>
      <div className="actions"><button type="button" className="principal" onClick={() => { setPublication(true); }}>{t("plateforme.arrets.publier")}</button></div>
      {avis.isPending && <p role="status">{t("commun.chargement")}</p>}
      {avis.isError && <AlerteErreur erreur={avis.error} />}
      {avis.data?.total === 0 && <p>{t("plateforme.arrets.aucun")}</p>}
      {avis.data !== undefined && avis.data.total > 0 && (
        <>
          <TableauAvisArret avis={avis.data.elements} maintenant={maintenant} onRetirer={setARetirer} />
          <Pagination libelle={t("plateforme.arrets.titre")} page={avis.data.page} totalPages={avis.data.totalPages} onChanger={setPage} />
        </>
      )}
      {publication && <Publication onFermer={() => { setPublication(false); }} />}
      {aRetirer !== null && <Retrait avis={aRetirer} debut={moment.format(new Date(aRetirer.debut))} onFermer={() => { setARetirer(null); }} />}
    </main>
  );
}

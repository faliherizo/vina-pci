import { useState } from "react";
import { useTranslation } from "react-i18next";
import { Link, useParams } from "react-router";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { useBilletPlateforme, useCaptureBillet, useChangerStatutBillet, usePeutTraiterBillets, useReclasserBillet, useRepondreAuDemandeur }
  from "../../application/cas-utilisation/useBilletsPlateforme";
import type { Billet, StatutFinal } from "../../domaine/modele/Billet";
import { estOuvertAuxReponses, statutsFinauxPossibles } from "../../domaine/regle/priorites";
import { AffichageCapture } from "../composant/AffichageCapture";
import { DetailsBillet } from "../composant/DetailsBillet";
import { FilMessages } from "../composant/FilMessages";
import { FormulaireReponse } from "../composant/FormulaireReponse";
import { ModaleReclassement } from "../modale/ModaleReclassement";
import { ModaleStatut } from "../modale/ModaleStatut";

/** Reclassement et changement de statut, chacun confirmé en modale ; l'erreur est oubliée à la fermeture. */
function Actions({ billet }: { readonly billet: Billet }) {
  const { t } = useTranslation();
  const reclasser = useReclasserBillet(billet.id);
  const changer = useChangerStatutBillet(billet.id);
  const [reclassement, setReclassement] = useState(false);
  const [statut, setStatut] = useState<StatutFinal | null>(null);
  const fermerReclassement = () => { reclasser.reset(); setReclassement(false); };
  const fermerStatut = () => { changer.reset(); setStatut(null); };
  return (
    <div className="actions">
      <button type="button" onClick={() => { setReclassement(true); }}>{t("soutien.reclassement.bouton")}</button>
      {statutsFinauxPossibles(billet.statut).map((possible) => (
        <button key={possible} type="button" onClick={() => { setStatut(possible); }}>{t(`soutien.changementStatut.${possible}.bouton`)}</button>
      ))}
      {reclassement && <ModaleReclassement actuelle={billet.priorite} erreur={reclasser.error} enCours={reclasser.isPending}
        onReclasser={(priorite) => { reclasser.mutate(priorite, { onSuccess: fermerReclassement }); }} onFermer={fermerReclassement} />}
      {statut !== null && <ModaleStatut statut={statut} erreur={changer.error} enCours={changer.isPending}
        onConfirmer={() => { changer.mutate(statut, { onSuccess: fermerStatut }); }} onFermer={fermerStatut} />}
    </div>
  );
}

function Contenu({ billet }: { readonly billet: Billet }) {
  const { t } = useTranslation();
  const peutTraiter = usePeutTraiterBillets();
  const repondre = useRepondreAuDemandeur(billet.id);
  const [estDemandee, setEstDemandee] = useState(false);
  const capture = useCaptureBillet(billet.id, estDemandee);
  return (
    <>
      {peutTraiter && <Actions billet={billet} />}
      <DetailsBillet billet={billet} avecOrigine />
      {billet.aCapture && <AffichageCapture capture={capture} estDemandee={estDemandee} onDemander={() => { setEstDemandee(true); }}
        avertissement={t("soutien.capture.avertissementEditeur")} />}
      <FilMessages messages={billet.messages} portee="plateforme" />
      {peutTraiter && <FormulaireReponse estOuvert={estOuvertAuxReponses(billet.statut)} avecAttente erreur={repondre.error}
        enCours={repondre.isPending} onEnvoyer={(reponse, apresEnvoi) => { repondre.mutate(reponse, { onSuccess: apresEnvoi }); }} />}
    </>
  );
}

/** Fiche du billet dans la console (ST-68, CA-4 à CA-6, UI-98) ; actions cachées sans `plateforme.soutien.traiter`. */
export function PageBilletPlateforme() {
  const { t } = useTranslation();
  const { id = "" } = useParams();
  const billet = useBilletPlateforme(id);
  return (
    <main>
      <h1>{t("soutien.billet.titre")}</h1>
      <p><Link to="/plateforme/billets">{t("soutien.billet.retourFile")}</Link></p>
      {billet.isPending && <p role="status">{t("commun.chargement")}</p>}
      {billet.isError && <AlerteErreur erreur={billet.error} />}
      {billet.data !== undefined && <Contenu billet={billet.data} />}
    </main>
  );
}

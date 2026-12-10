import { useState } from "react";
import { useTranslation } from "react-i18next";
import { Link, useParams } from "react-router";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { useMaCapture, useMonBillet, useRepondreAuSoutien } from "../../application/cas-utilisation/useSoutien";
import type { Billet } from "../../domaine/modele/Billet";
import { estOuvertAuxReponses } from "../../domaine/regle/priorites";
import { AffichageCapture } from "../composant/AffichageCapture";
import { DetailsBillet } from "../composant/DetailsBillet";
import { FilMessages } from "../composant/FilMessages";
import { FormulaireReponse } from "../composant/FormulaireReponse";
import { useFormatMoment } from "../composant/useFormatMoment";

/** Consultations de la capture par l'éditeur (ADR 0060, transparence). */
function Consultations({ billet }: { readonly billet: Billet }) {
  const { t } = useTranslation();
  const moment = useFormatMoment();
  const [estDemandee, setEstDemandee] = useState(false);
  const capture = useMaCapture(billet.id, estDemandee);
  return (
    <>
      <AffichageCapture capture={capture} estDemandee={estDemandee} onDemander={() => { setEstDemandee(true); }}
        avertissement={t("soutien.capture.avertissementDemandeur")} />
      <section aria-labelledby="titre-consultations">
        <h2 id="titre-consultations">{t("soutien.consultations.titre")}</h2>
        {billet.consultationsCapture.length === 0 ? <p>{t("soutien.consultations.aucune")}</p> : (
          <ul>
            {billet.consultationsCapture.map((consultation) => (
              <li key={consultation.consulteeLe}>{t("soutien.consultations.ligne", { moment: moment(consultation.consulteeLe) })}</li>
            ))}
          </ul>
        )}
      </section>
    </>
  );
}

function Contenu({ billet }: { readonly billet: Billet }) {
  const repondre = useRepondreAuSoutien(billet.id);
  return (
    <>
      <DetailsBillet billet={billet} avecOrigine={false} />
      {billet.aCapture && <Consultations billet={billet} />}
      <FilMessages messages={billet.messages} portee="tenant" />
      <FormulaireReponse estOuvert={estOuvertAuxReponses(billet.statut)} avecAttente={false} erreur={repondre.error} enCours={repondre.isPending}
        onEnvoyer={(reponse, apresEnvoi) => { repondre.mutate(reponse.texte, { onSuccess: apresEnvoi }); }} />
    </>
  );
}

/** Fiche du billet pour son demandeur (ST-68, CA-3) : fil, consultations de la capture, réponse tant qu'il n'est pas fermé. */
export function PageMonBillet() {
  const { t } = useTranslation();
  const { id = "" } = useParams();
  const billet = useMonBillet(id);
  return (
    <main>
      <h1>{t("soutien.billet.titre")}</h1>
      <p><Link to="/soutien/billets">{t("soutien.billet.retourMesBillets")}</Link></p>
      {billet.isPending && <p role="status">{t("commun.chargement")}</p>}
      {billet.isError && <AlerteErreur erreur={billet.error} />}
      {billet.data !== undefined && <Contenu billet={billet.data} />}
    </main>
  );
}

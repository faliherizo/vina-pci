import { useState, type SyntheticEvent } from "react";
import { useTranslation } from "react-i18next";
import type { ErreurApi } from "../../../commun/domaine/erreur/ErreursApi";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { ChampFormulaire, valeurDuChamp } from "../../../commun/ui/composant/ChampFormulaire";
import { useSignalerBillet } from "../../application/cas-utilisation/useSoutien";
import type { Capture, NouveauBillet } from "../../domaine/modele/Billet";
import { prioriteSaisie } from "../../domaine/regle/priorites";
import { validerSaisie } from "../../domaine/regle/saisieBillet";
import { ApercuCapture } from "./ApercuCapture";
import { CaseACocher } from "./CaseACocher";
import { ChampTexteLong } from "./ChampTexteLong";
import { ChoixPriorite } from "./ChoixPriorite";

interface Proprietes {
  readonly capture: Capture | null;
  /** Chemin de la page signalée, sans la chaîne de requête (qui peut porter une recherche). */
  readonly ecran: string;
  readonly onEnvoye: (id: string) => void;
}

function saisie(donnees: FormData, capture: Capture | null, ecran: string): NouveauBillet {
  return { titre: valeurDuChamp(donnees, "titre"), description: valeurDuChamp(donnees, "description"),
    priorite: prioriteSaisie(valeurDuChamp(donnees, "priorite")), ecran, capture,
    consentementEnvoi: donnees.has("consentementEnvoi"), attestationCapture: capture !== null && donnees.has("attestationCapture") };
}

/** Signalement (ST-68, CA-1 et CA-7) : la saisie est vérifiée comme le serveur le fera, toutes les erreurs en une fois. */
export function FormulaireSignalement({ capture, ecran, onEnvoye }: Proprietes) {
  const { t } = useTranslation();
  const signaler = useSignalerBillet();
  const [estJointe, setEstJointe] = useState(capture !== null);
  const [refus, setRefus] = useState<ErreurApi | null>(null);
  const erreur = refus ?? signaler.error;
  const soumettre = (evenement: SyntheticEvent<HTMLFormElement>) => {
    evenement.preventDefault();
    const nouveau = saisie(new FormData(evenement.currentTarget), estJointe ? capture : null, ecran);
    const invalide = validerSaisie(nouveau);
    setRefus(invalide);
    if (invalide === null) signaler.mutate(nouveau, { onSuccess: onEnvoye });
  };
  return (
    <form onSubmit={soumettre} noValidate>
      {erreur !== null && <AlerteErreur erreur={erreur} />}
      <ApercuCapture capture={capture} estJointe={estJointe} onBasculer={setEstJointe} erreur={erreur} />
      <ChampFormulaire libelle={t("soutien.champs.titre")} nom="titre" erreur={erreur} />
      <ChoixPriorite nom="priorite" erreur={erreur} />
      <ChampTexteLong libelle={t("soutien.champs.description")} nom="description" erreur={erreur} aide={t("soutien.signalement.aideDescription")} />
      <CaseACocher libelle={t("soutien.champs.consentementEnvoi")} nom="consentementEnvoi" erreur={erreur} />
      {estJointe && <CaseACocher libelle={t("soutien.champs.attestationCapture")} nom="attestationCapture" erreur={erreur} />}
      <button type="submit" disabled={signaler.isPending}>{t("soutien.signalement.envoyer")}</button>
    </form>
  );
}

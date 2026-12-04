import { useState, type SyntheticEvent } from "react";
import { useTranslation } from "react-i18next";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { ChampFormulaire, valeurDuChamp } from "../../../commun/ui/composant/ChampFormulaire";
import { ModaleDialogue } from "../../../commun/ui/composant/ModaleDialogue";
import type { NouvelAvisArret } from "../../domaine/modele/ArretPlanifie";
import { instantSaisi } from "../../domaine/regle/arrets";
import { CiblesAvisArret } from "../composant/CiblesAvisArret";

interface Proprietes {
  readonly erreur: unknown;
  readonly enCours: boolean;
  readonly onPublier: (avis: NouvelAvisArret) => void;
  readonly onFermer: () => void;
}

function basculer(choisis: ReadonlySet<string>, locataire: string): ReadonlySet<string> {
  const suivants = new Set(choisis);
  if (!suivants.delete(locataire)) suivants.add(locataire);
  return suivants;
}

/** Publication d'un avis d'arrêt planifié (ST-41, UI-78) : période en heure locale, message bilingue, tenants visés. */
export function ModaleAvisArret({ erreur, enCours, onPublier, onFermer }: Proprietes) {
  const { t } = useTranslation();
  const [estTous, setEstTous] = useState(true);
  const [choisis, setChoisis] = useState<ReadonlySet<string>>(new Set());
  const publier = (evenement: SyntheticEvent<HTMLFormElement>) => {
    evenement.preventDefault();
    const donnees = new FormData(evenement.currentTarget);
    onPublier({ debut: instantSaisi(valeurDuChamp(donnees, "debut")), fin: instantSaisi(valeurDuChamp(donnees, "fin")),
      messageFr: valeurDuChamp(donnees, "messageFr"), messageEn: valeurDuChamp(donnees, "messageEn"), tousLesLocataires: estTous,
      locataires: estTous ? [] : [...choisis] });
  };
  return (
    <ModaleDialogue titre={t("plateforme.arrets.publier")} onFermer={onFermer}>
      <p>{t("plateforme.arrets.rappel")}</p>
      {erreur !== null && <AlerteErreur erreur={erreur} />}
      <form onSubmit={publier} noValidate>
        <ChampFormulaire libelle={t("plateforme.arrets.debut")} nom="debut" type="datetime-local" erreur={erreur} aide={t("plateforme.arrets.aideDate")} />
        <ChampFormulaire libelle={t("plateforme.arrets.fin")} nom="fin" type="datetime-local" erreur={erreur} />
        <ChampFormulaire libelle={t("plateforme.arrets.messageFr")} nom="messageFr" erreur={erreur} aide={t("plateforme.arrets.aideMessage")} />
        <ChampFormulaire libelle={t("plateforme.arrets.messageEn")} nom="messageEn" erreur={erreur} />
        <CiblesAvisArret estTous={estTous} choisis={choisis} erreur={erreur} onTous={setEstTous}
          onBasculer={(locataire) => { setChoisis((avant) => basculer(avant, locataire)); }} />
        <div className="actions">
          <button type="submit" className="principal" disabled={enCours}>{t("plateforme.arrets.publierAvis")}</button>
          <button type="button" onClick={onFermer}>{t("commun.annuler")}</button>
        </div>
      </form>
    </ModaleDialogue>
  );
}

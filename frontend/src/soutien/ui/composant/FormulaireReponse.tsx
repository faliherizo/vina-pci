import { useState, type SyntheticEvent } from "react";
import { useTranslation } from "react-i18next";
import type { ErreurApi } from "../../../commun/domaine/erreur/ErreursApi";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { valeurDuChamp } from "../../../commun/ui/composant/ChampFormulaire";
import type { ReponseEditeur } from "../../domaine/modele/Billet";
import { validerMessage } from "../../domaine/regle/saisieBillet";
import { CaseACocher } from "./CaseACocher";
import { ChampTexteLong } from "./ChampTexteLong";

interface Proprietes {
  /** Faux pour un billet fermé : la réponse est désactivée et l'explication affichée (`soutien.billet-ferme`). */
  readonly estOuvert: boolean;
  /** Case « en attente du demandeur » : réponse de l'éditeur seulement. */
  readonly avecAttente: boolean;
  readonly erreur: unknown;
  readonly enCours: boolean;
  /** `apresEnvoi` vide le formulaire une fois la réponse acceptée. */
  readonly onEnvoyer: (reponse: ReponseEditeur, apresEnvoi: () => void) => void;
}

/** Réponse au fil du billet ; un texte vide est signalé sans aller-retour. */
export function FormulaireReponse({ estOuvert, avecAttente, erreur, enCours, onEnvoyer }: Proprietes) {
  const { t } = useTranslation();
  const [refus, setRefus] = useState<ErreurApi | null>(null);
  const affichee = refus ?? erreur;
  const soumettre = (evenement: SyntheticEvent<HTMLFormElement>) => {
    evenement.preventDefault();
    const formulaire = evenement.currentTarget;
    const donnees = new FormData(formulaire);
    const texte = valeurDuChamp(donnees, "texte");
    const invalide = validerMessage(texte);
    setRefus(invalide);
    if (invalide === null) onEnvoyer({ texte, attendreDemandeur: donnees.has("attendreDemandeur") }, () => { formulaire.reset(); });
  };
  return (
    <section aria-labelledby="titre-reponse">
      <h2 id="titre-reponse">{t("soutien.reponse.titre")}</h2>
      {!estOuvert && <p>{t("soutien.reponse.ferme")}</p>}
      {affichee !== null && <AlerteErreur erreur={affichee} />}
      <form onSubmit={soumettre} noValidate>
        <ChampTexteLong libelle={t("soutien.champs.message")} nom="texte" erreur={affichee} estDesactive={!estOuvert} />
        {avecAttente && estOuvert && <CaseACocher libelle={t("soutien.champs.attendreDemandeur")} nom="attendreDemandeur" erreur={null} />}
        <button type="submit" disabled={!estOuvert || enCours}>{t("soutien.reponse.envoyer")}</button>
      </form>
    </section>
  );
}

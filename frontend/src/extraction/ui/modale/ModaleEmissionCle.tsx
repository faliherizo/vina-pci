import { useId, type SyntheticEvent } from "react";
import { useTranslation } from "react-i18next";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { ChampFormulaire, valeurDuChamp } from "../../../commun/ui/composant/ChampFormulaire";
import { ModaleDialogue } from "../../../commun/ui/composant/ModaleDialogue";
import { useEmettreCle } from "../../application/cas-utilisation/useExtraction";
import type { CleEmise } from "../../domaine/modele/CleExtraction";
import { requetePowerQuery } from "../../domaine/regle/requetePowerQuery";

interface Proprietes {
  readonly origine: string;
  readonly onFermer: () => void;
}

/**
 * Émission d'une clé (ST-45, ADR 0049) : libellé et durée, puis la clé complète, montrée une seule fois, avec la requête Power Query
 * prête à coller. Fermer la modale efface la clé de l'écran et de la mémoire.
 */
export function ModaleEmissionCle({ origine, onFermer }: Proprietes) {
  const { t } = useTranslation();
  const emission = useEmettreCle();
  const soumettre = (evenement: SyntheticEvent<HTMLFormElement>) => {
    evenement.preventDefault();
    const donnees = new FormData(evenement.currentTarget);
    emission.mutate({ libelle: valeurDuChamp(donnees, "libelle").trim(), joursValidite: valeurDuChamp(donnees, "joursValidite") });
  };
  /** La clé quitte aussi la mémoire (cache de la mutation), pas seulement l'écran. */
  const fermer = () => {
    emission.reset();
    onFermer();
  };
  return (
    <ModaleDialogue titre={t("extraction.emission.titre")} onFermer={fermer}>
      {emission.data === undefined ? (
        <>
          {emission.isError && <AlerteErreur erreur={emission.error} />}
          <p>{t("extraction.emission.explication")}</p>
          <form onSubmit={soumettre} noValidate>
            <ChampFormulaire libelle={t("extraction.champ.libelle")} nom="libelle" erreur={emission.error} />
            <ChampFormulaire libelle={t("extraction.champ.joursValidite")} nom="joursValidite" type="number" erreur={emission.error}
              aide={t("extraction.champ.joursValiditeAide")} />
            <button type="submit" disabled={emission.isPending}>{t("extraction.emission.emettre")}</button>
          </form>
        </>
      ) : (
        <CleRemise emise={emission.data} origine={origine} />
      )}
    </ModaleDialogue>
  );
}

function CleRemise({ emise, origine }: { readonly emise: CleEmise; readonly origine: string }) {
  const { t, i18n } = useTranslation();
  const idCle = useId();
  const idRequete = useId();
  const echeance = new Intl.DateTimeFormat(i18n.language, { dateStyle: "long" }).format(new Date(emise.expireLe));
  return (
    <>
      <p role="status"><strong>{t("extraction.emise.avertissement", { echeance })}</strong></p>
      <label htmlFor={idCle}>{t("extraction.emise.cle")}</label>
      <textarea id={idCle} readOnly rows={3} value={emise.cle} />
      <h3>{t("extraction.emise.consignes")}</h3>
      <ol>
        <li>{t("extraction.emise.etape1")}</li>
        <li>{t("extraction.emise.etape2")}</li>
        <li>{t("extraction.emise.etape3")}</li>
      </ol>
      <label htmlFor={idRequete}>{t("extraction.emise.requete")}</label>
      <textarea id={idRequete} readOnly rows={8} value={requetePowerQuery(origine, emise.cle, new Date().getFullYear())} />
    </>
  );
}

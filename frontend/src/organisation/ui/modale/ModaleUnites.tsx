import type { SyntheticEvent } from "react";
import { useTranslation } from "react-i18next";
import { libelleTraduit } from "../../../commun/domaine/regle/libelleTraduit";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { ChampFormulaire, valeurDuChamp } from "../../../commun/ui/composant/ChampFormulaire";
import { ChampSelection } from "../../../commun/ui/composant/ChampSelection";
import { ModaleDialogue } from "../../../commun/ui/composant/ModaleDialogue";
import { useClienteles } from "../../application/cas-utilisation/useClienteles";
import { useAttribuerClientele } from "../../application/cas-utilisation/useCommandesClienteles";
import { useCreerUnite } from "../../application/cas-utilisation/useCreerUnite";
import { useUnites } from "../../application/cas-utilisation/useUnites";
import { peutEtreFermee, type Clientele, type Installation, type Unite } from "../../domaine/modele/Installation";
import { normaliserCode } from "../../domaine/regle/normaliserCode";

interface Proprietes {
  readonly installation: Installation;
  readonly onFermer: () => void;
}

interface ProprietesClientele {
  readonly installation: string;
  readonly unite: Unite;
  readonly clienteles: readonly Clientele[];
}

/** Clientèle d'une unité (ST-36 b) : seules les valeurs en vigueur se proposent ; l'option vide retire la clientèle. */
function ClienteleUnite({ installation, unite, clienteles }: ProprietesClientele) {
  const { t, i18n } = useTranslation();
  const attribution = useAttribuerClientele(installation);
  const soumettre = (evenement: SyntheticEvent<HTMLFormElement>) => {
    evenement.preventDefault();
    attribution.mutate({ unite: unite.id, clientele: valeurDuChamp(new FormData(evenement.currentTarget), "clienteleId") });
  };
  const options = clienteles.filter((clientele) => clientele.estEnVigueur || clientele.id === unite.clienteleId).map((clientele) => ({
    valeur: clientele.id, libelle: `${clientele.code} — ${libelleTraduit(clientele.libelles, i18n.language, clientele.code)}`,
  }));
  return (
    <form onSubmit={soumettre} noValidate>
      {attribution.isError && <AlerteErreur erreur={attribution.error} />}
      <ChampSelection libelle={t("organisation.unites.clienteleDe", { code: unite.code })} nom="clienteleId" options={options}
        optionVide={t("organisation.unites.sansClientele")} valeurInitiale={unite.clienteleId ?? ""} erreur={attribution.error} />
      <button type="submit" disabled={attribution.isPending}
        aria-label={t("organisation.unites.attribuerDe", { code: unite.code })}>{t("organisation.unites.attribuer")}</button>
      {attribution.isSuccess && <p role="status">{t("organisation.unites.clienteleEnregistree")}</p>}
    </form>
  );
}

/** Unité listée, et sa clientèle quand le tenant a désigné un catalogue de clientèles. */
function LigneUnite({ installation, unite, clienteles }: ProprietesClientele) {
  return (
    <li>
      {`${unite.code} — ${unite.nom}`}
      {clienteles.length > 0 && <ClienteleUnite installation={installation} unite={unite} clienteles={clienteles} />}
    </li>
  );
}

/** Unités d'une installation et ajout d'une unité (MT-03, CA-3) ; aucun ajout dans une installation fermée (CA-4). */
export function ModaleUnites({ installation, onFermer }: Proprietes) {
  const { t } = useTranslation();
  const unites = useUnites(installation.id);
  const clienteles = useClienteles();
  const creation = useCreerUnite(installation.id);
  const soumettre = (evenement: SyntheticEvent<HTMLFormElement>) => {
    evenement.preventDefault();
    const formulaire = evenement.currentTarget;
    const donnees = new FormData(formulaire);
    creation.mutate({ code: normaliserCode(valeurDuChamp(donnees, "code")), nom: valeurDuChamp(donnees, "nom") },
      { onSuccess: () => formulaire.reset() });
  };
  return (
    <ModaleDialogue titre={t("organisation.unites.titre", { code: installation.code })} onFermer={onFermer}>
      {unites.isPending && <p role="status">{t("commun.chargement")}</p>}
      {unites.isError && <AlerteErreur erreur={unites.error} />}
      {unites.data?.length === 0 && <p>{t("organisation.unites.aucune")}</p>}
      {unites.data !== undefined && unites.data.length > 0 && (
        <ul aria-label={t("organisation.unites.liste")}>
          {unites.data.map((unite) => (
            <LigneUnite key={unite.id} installation={installation.id} unite={unite} clienteles={clienteles.data ?? []} />
          ))}
        </ul>
      )}
      {peutEtreFermee(installation) ? (
        <form onSubmit={soumettre} noValidate>
          {creation.isError && <AlerteErreur erreur={creation.error} />}
          <ChampFormulaire libelle={t("organisation.champ.code")} aide={t("organisation.champ.aideCode")} nom="code" erreur={creation.error} />
          <ChampFormulaire libelle={t("organisation.champ.nom")} nom="nom" erreur={creation.error} />
          <button type="submit" disabled={creation.isPending}>{t("organisation.unites.ajouter")}</button>
        </form>
      ) : (
        <p>{t("organisation.unites.fermee")}</p>
      )}
    </ModaleDialogue>
  );
}

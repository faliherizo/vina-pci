import type { SyntheticEvent } from "react";
import { useTranslation } from "react-i18next";
import { libelleTraduit } from "../../../commun/domaine/regle/libelleTraduit";
import { ErreurApi } from "../../../commun/domaine/erreur/ErreursApi";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { valeurDuChamp } from "../../../commun/ui/composant/ChampFormulaire";
import { ChampSelection } from "../../../commun/ui/composant/ChampSelection";
import { useDefinirDesignation } from "../../application/cas-utilisation/useTransmission";
import type { Designation, ReferentielDesignation } from "../../domaine/modele/Transmission";
import { valeursProposees } from "../../domaine/regle/valeursProposees";

/** Le code accompagne le libellé, comme ailleurs dans l'application : deux valeurs homonymes restent distinctes. */
function libelleAvecCode(valeur: { code: string; libelles: Readonly<Record<string, string>> }, langue: string): string {
  return `${valeur.code} — ${libelleTraduit(valeur.libelles, langue, valeur.code)}`;
}

/** Désignation saisie : état (vide : aucun), programmes cochés, renvoi des portages et mode manuel cochés. */
function designationSaisie(formulaire: FormData): Designation {
  const etat = valeurDuChamp(formulaire, "etatDeclencheur");
  return { etatDeclencheur: etat === "" ? null : etat, programmes: formulaire.getAll("programmes").filter((valeur) => typeof valeur === "string"),
    portagesVersAdmission: formulaire.has("portagesVersAdmission"), declarationsManuelles: formulaire.has("declarationsManuelles") };
}

/** Renvoi du statut de porteur au système d'admission (ST-28), décrit par son aide. */
function CaseRenvoiPortages({ estActif }: { readonly estActif: boolean }) {
  const { t } = useTranslation();
  return (
    <>
      <label className="case">
        <input type="checkbox" name="portagesVersAdmission" defaultChecked={estActif} aria-describedby="aide-portages-admission" />
        {` ${t("transmission.designation.portagesVersAdmission")}`}
      </label>
      <p id="aide-portages-admission">{t("transmission.designation.aidePortages")}</p>
    </>
  );
}

/** Déclarations SI-SPIN saisies à la main si l'interface n'est pas en service (ST-76, réponses E-115 et E-117). */
function CaseDeclarationsManuelles({ estActif }: { readonly estActif: boolean }) {
  const { t } = useTranslation();
  return (
    <>
      <label className="case">
        <input type="checkbox" name="declarationsManuelles" defaultChecked={estActif} aria-describedby="aide-declarations-manuelles" />
        {` ${t("transmission.designation.declarationsManuelles")}`}
      </label>
      <p id="aide-declarations-manuelles">{t("transmission.designation.aideDeclarationsManuelles")}</p>
    </>
  );
}

interface Proprietes {
  readonly referentiel: ReferentielDesignation;
  readonly designation: Designation;
}

/**
 * Déclencheur de la transmission (ST-07 a, règle 1) : l'état du workflow qui transmet un cas et les programmes déclarables,
 * choisis parmi les catalogues du tenant. Sans état désigné, rien n'est transmis. Cases du renvoi des portages à l'admission (ST-28)
 * et de la saisie manuelle des déclarations SI-SPIN (ST-76).
 */
export function DesignationTransmission({ referentiel, designation }: Proprietes) {
  const { t, i18n } = useTranslation();
  const definir = useDefinirDesignation();
  const codeProgrammes = definir.error instanceof ErreurApi ? definir.error.erreurDuChamp("programmes") : undefined;
  const libelle = (valeur: { code: string; libelles: Readonly<Record<string, string>> }) => libelleAvecCode(valeur, i18n.language);
  const option = (valeur: { id: string; code: string; libelles: Readonly<Record<string, string>> }) => ({ valeur: valeur.id,
    libelle: libelle(valeur) });
  const etats = valeursProposees(referentiel.etats, designation.etatDeclencheur === null ? [] : [designation.etatDeclencheur]);
  const enregistrer = (evenement: SyntheticEvent<HTMLFormElement>) => {
    evenement.preventDefault();
    definir.mutate(designationSaisie(new FormData(evenement.currentTarget)));
  };
  return (
    <section aria-labelledby="titre-designation">
      <h2 id="titre-designation">{t("transmission.designation.titre")}</h2>
      <p>{t("transmission.designation.explication")}</p>
      {definir.isError && <AlerteErreur erreur={definir.error} />}
      <form aria-labelledby="titre-designation" onSubmit={enregistrer} noValidate>
        <ChampSelection libelle={t("transmission.designation.etat")} nom="etatDeclencheur" options={etats.map(option)} erreur={definir.error}
          optionVide={t("transmission.designation.aucunEtat")} valeurInitiale={designation.etatDeclencheur ?? ""} />
        <fieldset className="champ-formulaire" aria-describedby={codeProgrammes === undefined ? undefined : "erreur-programmes"}>
          <legend>{t("transmission.designation.programmes")}</legend>
          {referentiel.programmes.length === 0 && <p>{t("transmission.designation.aucunProgramme")}</p>}
          {valeursProposees(referentiel.programmes, designation.programmes).map((programme) => (
            <label key={programme.id} className="case">
              <input type="checkbox" name="programmes" value={programme.id} defaultChecked={designation.programmes.includes(programme.id)} />
              {` ${libelle(programme)}`}
            </label>
          ))}
          {codeProgrammes !== undefined && <p id="erreur-programmes" className="erreur-champ">{t(`commun.erreur.${codeProgrammes}`)}</p>}
        </fieldset>
        <CaseRenvoiPortages estActif={designation.portagesVersAdmission} />
        <CaseDeclarationsManuelles estActif={designation.declarationsManuelles} />
        <button type="submit" className="principal" disabled={definir.isPending}>{t("transmission.designation.enregistrer")}</button>
      </form>
      {definir.isSuccess && <p role="status">{t("transmission.designation.enregistree")}</p>}
    </section>
  );
}

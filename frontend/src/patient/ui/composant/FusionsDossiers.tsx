import { useTranslation } from "react-i18next";
import { Link } from "react-router";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { useFusionsPatient } from "../../application/cas-utilisation/useFusionsPatient";
import type { FusionDossiers as Fusion } from "../../domaine/modele/Patient";
import { survivantDe } from "../../domaine/regle/survivantDe";

interface Proprietes {
  readonly patient: string;
  /** Ouvre la défusion de cette fusion active ; la page porte la modale. */
  readonly onDefaire: (fusion: string) => void;
}

interface ProprietesFusion {
  readonly patient: string;
  readonly fusion: Fusion;
  readonly onDefaire: (fusion: string) => void;
}

function lien(patient: string) {
  return `/patients/${encodeURIComponent(patient)}`;
}

/** Une fusion : l'autre dossier en lien, l'origine, l'état ; une fusion active se défait par la modale (R-6). */
function ElementFusion({ patient, fusion, onDefaire }: ProprietesFusion) {
  const { t, i18n } = useTranslation();
  const moment = new Intl.DateTimeFormat(i18n.language, { dateStyle: "short", timeStyle: "short" });
  const estSurvivant = fusion.survivantId === patient;
  const autre = estSurvivant ? fusion.absorbeId : fusion.survivantId;
  return (
    <li>
      <p>{t(estSurvivant ? "patient.fusion.aAbsorbe" : "patient.fusion.aEteAbsorbe")}</p>
      <Link to={lien(autre)}>{t(estSurvivant ? "patient.fusion.dossierAbsorbe" : "patient.fusion.dossierSurvivant")}</Link>
      <p>{t("patient.fusion.appliquee", { le: moment.format(new Date(fusion.appliqueeLe)), origine: fusion.origine })}</p>
      {fusion.defusion === null ? (
        <button type="button" onClick={() => onDefaire(fusion.id)}>{t("patient.fusion.defaire")}</button>
      ) : (
        <p>{t("patient.fusion.defaite", { par: fusion.defusion.par, le: moment.format(new Date(fusion.defusion.le)),
          motif: fusion.defusion.motif })}</p>
      )}
    </li>
  );
}

/** Fusions de dossiers de la fiche (ST-38) : un dossier absorbé l'annonce et renvoie au survivant ; aucune donnée n'est déplacée. */
export function FusionsDossiers({ patient, onDefaire }: Proprietes) {
  const { t } = useTranslation();
  const fusions = useFusionsPatient(patient);
  const survivant = survivantDe(patient, fusions.data ?? []);
  return (
    <section aria-labelledby="titre-fusions">
      <h3 id="titre-fusions">{t("patient.fusion.titre")}</h3>
      {fusions.isError && <AlerteErreur erreur={fusions.error} />}
      {survivant !== null && (
        <div role="note">
          {/* Lien sur sa propre ligne : à la suite d'un texte qui passe à la ligne, sa cible de 44 px recouvrirait ce texte. */}
          <p>{t("patient.fusion.absorbe")}</p>
          <Link to={lien(survivant)}>{t("patient.fusion.dossierSurvivant")}</Link>
        </div>
      )}
      {fusions.data?.length === 0 && <p>{t("patient.fusion.aucune")}</p>}
      {fusions.data !== undefined && fusions.data.length > 0 && (
        <ul>
          {fusions.data.map((fusion) => <ElementFusion key={fusion.id} patient={patient} fusion={fusion} onDefaire={onDefaire} />)}
        </ul>
      )}
    </section>
  );
}

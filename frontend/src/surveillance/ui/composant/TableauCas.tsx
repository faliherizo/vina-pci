import { LectureSeuleDossierOrigine, MentionDossierOrigine } from "../../../commun/ui/composant/MentionDossierOrigine";
import { estDossierAbsorbe } from "../../../commun/domaine/regle/dossierOrigine";
import { useTranslation } from "react-i18next";
import { Link } from "react-router";
import type { Cas, InstallationCas, OrigineCas, ParametresSurveillance } from "../../domaine/modele/Surveillance";
import { etatCourant, libelleValeur } from "../../domaine/regle/workflow";

/** Action proposée sur une ligne (ouvrir, corriger) ; `null` : aucune. */
export interface ActionCas {
  readonly libelle: string;
  readonly onActiver: () => void;
}

interface Proprietes {
  readonly titre: string;
  readonly cas: readonly Cas[];
  readonly parametres: ParametresSurveillance;
  readonly installations: readonly InstallationCas[];
  readonly action: (cas: Cas, programme: string) => ActionCas | null;
  readonly avecFiche: boolean;
  /** Dossier consulté : un cas d'un dossier absorbé porte sa mention et n'offre aucune action ici (ST-38 b). */
  readonly patient?: string | undefined;
}

type ProprietesLigne = Omit<Proprietes, "titre" | "cas"> & { readonly cas: Cas };

/** Libellé de l'origine : détecté par sa version, déclaré par son auteur, repris de son système source (ST-49). */
function libelleOrigine(origine: OrigineCas, t: ReturnType<typeof useTranslation>["t"]): string {
  switch (origine.nature) {
    case "detection": return t("surveillance.cas.origine.detection", { numero: origine.numeroVersion });
    case "declaration": return t("surveillance.cas.origine.declaration", { auteur: origine.auteur });
    case "reprise": return t("surveillance.cas.origine.reprise", { systeme: origine.systeme });
  }
}

function LigneCas({ cas, parametres, installations, action, avecFiche, patient }: ProprietesLigne) {
  const { t, i18n } = useTranslation();
  const moment = new Intl.DateTimeFormat(i18n.language, { dateStyle: "short", timeStyle: "short" });
  const programme = libelleValeur(parametres.programmes, cas.programmeId, i18n.language);
  const etat = etatCourant(cas, parametres.workflow);
  const estAbsorbe = patient !== undefined && estDossierAbsorbe(patient, cas.patientId);
  const proposee = estAbsorbe ? null : action(cas, programme);
  return (
    <tr>
      <td>{moment.format(new Date(cas.signaleLe))}</td>
      <td>{cas.debut}</td>
      <td>{programme} <MentionDossierOrigine patient={patient} origine={cas.patientId} /></td>
      <td>{installations.find((installation) => installation.id === cas.installationId)?.code ?? t("surveillance.cas.sansInstallation")}</td>
      <td>{libelleOrigine(cas.origine, t)}</td>
      <td>{etat === null ? t("surveillance.cas.etatInconnu") : libelleValeur(parametres.etats, etat, i18n.language)}</td>
      <td>{t(`surveillance.cas.acquisition.${cas.acquisition}`)}</td>
      <td>
        {estAbsorbe && <LectureSeuleDossierOrigine />}
        {proposee !== null && <button type="button" onClick={proposee.onActiver}>{proposee.libelle}</button>}
        {avecFiche && <Link to={`/patients/${encodeURIComponent(cas.patientId)}`}>{t("surveillance.cas.action.fiche")}</Link>}
      </td>
    </tr>
  );
}

/** Cas d'une page du registre, libellés avec les valeurs des catalogues désignés ; l'état sans décision est l'état initial. */
export function TableauCas({ titre, cas, ...autres }: Proprietes) {
  const { t } = useTranslation();
  return (
    <table>
      <caption>{titre}</caption>
      <thead>
        <tr>
          <th scope="col">{t("surveillance.cas.colonne.signaleLe")}</th>
          <th scope="col">{t("surveillance.cas.colonne.debut")}</th>
          <th scope="col">{t("surveillance.cas.colonne.programme")}</th>
          <th scope="col">{t("surveillance.cas.colonne.installation")}</th>
          <th scope="col">{t("surveillance.cas.colonne.origine")}</th>
          <th scope="col">{t("surveillance.cas.colonne.etat")}</th>
          <th scope="col">{t("surveillance.cas.colonne.acquisition")}</th>
          <th scope="col">{t("surveillance.cas.colonne.actions")}</th>
        </tr>
      </thead>
      <tbody>{cas.map((ligne) => <LigneCas key={ligne.id} cas={ligne} {...autres} />)}</tbody>
    </table>
  );
}

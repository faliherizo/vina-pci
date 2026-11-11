import { useTranslation } from "react-i18next";
import type { InstallationGeree, ParametresPrecaution, Precaution } from "../../domaine/modele/Precaution";
import { libelleValeur } from "../../domaine/regle/libelleValeur";

interface Proprietes {
  readonly precautions: readonly Precaution[];
  readonly parametres: ParametresPrecaution;
  readonly installations: readonly InstallationGeree[];
  readonly onLever: (precaution: Precaution, libelle: string) => void;
}

type ProprietesLigne = Omit<Proprietes, "precautions"> & { readonly precaution: Precaution };

/** Une précaution : la levée n'est proposée que si elle est active ; sinon, sa fin et son motif. */
function LignePrecaution({ precaution, parametres, installations, onLever }: ProprietesLigne) {
  const { t, i18n } = useTranslation();
  const date = new Intl.DateTimeFormat(i18n.language, { dateStyle: "short", timeStyle: "short" });
  const libelle = libelleValeur(parametres.types, precaution.typeId, i18n.language);
  const { levee } = precaution;
  return (
    <tr>
      <td>{libelle}</td>
      <td>{libelleValeur(parametres.motifs, precaution.motifId, i18n.language)}</td>
      <td>{installations.find((installation) => installation.id === precaution.installationId)?.code ?? precaution.installationId}</td>
      <td>{date.format(new Date(precaution.debut))}</td>
      <td>
        {levee === null
          ? <button type="button" onClick={() => onLever(precaution, libelle)}>{t("precaution.action.lever", { precaution: libelle })}</button>
          : t("precaution.levee.etat", { fin: date.format(new Date(levee.fin)),
            motif: libelleValeur(parametres.motifsLevee, levee.motifLeveeId, i18n.language) })}
      </td>
    </tr>
  );
}

/** Précautions d'une page de résultats, libellées avec les valeurs des catalogues désignés. */
export function TableauPrecautions({ precautions, ...autres }: Proprietes) {
  const { t } = useTranslation();
  return (
    <table>
      <caption>{t("precaution.titre")}</caption>
      <thead>
        <tr>
          <th scope="col">{t("precaution.champ.type")}</th>
          <th scope="col">{t("precaution.champ.motif")}</th>
          <th scope="col">{t("precaution.champ.installation")}</th>
          <th scope="col">{t("precaution.champ.debut")}</th>
          <th scope="col">{t("precaution.colonne.etat")}</th>
        </tr>
      </thead>
      <tbody>{precautions.map((precaution) => <LignePrecaution key={precaution.id} precaution={precaution} {...autres} />)}</tbody>
    </table>
  );
}

import { useTranslation } from "react-i18next";
import { NavigationListe } from "../../../commun/ui/composant/NavigationListe";
import { useListePaginee } from "../../../commun/ui/composant/useListePaginee";
import type { InstallationEclosion, ParametresEclosion, Signal } from "../../domaine/modele/Eclosion";
import { libelleValeur } from "../../domaine/regle/libelleValeur";
import { codeInstallation } from "../../domaine/regle/optionsEclosion";

interface Proprietes {
  readonly signaux: readonly Signal[];
  readonly parametres: ParametresEclosion;
  readonly installations: readonly InstallationEclosion[];
  readonly onInvestiguer: (signal: Signal) => void;
}

/** Signaux de regroupement (CA-1) : une proposition d'investigation, jamais une éclosion créée d'office (règle 2). */
export function ListeSignaux({ signaux, parametres, installations, onInvestiguer }: Proprietes) {
  const { t, i18n } = useTranslation();
  const texte = (signal: Signal) => `${libelleValeur(parametres.programmes, signal.programmeId, i18n.language)} ${codeInstallation(installations, signal.installationId)}`;
  const liste = useListePaginee(signaux, texte);
  if (signaux.length === 0) return <p>{t("eclosion.signal.aucun")}</p>;
  return (
    <NavigationListe libelle={t("eclosion.signal.titre")} liste={liste} total={signaux.length}>
    <ul className="signaux">
      {liste.visibles.map((signal) => {
        const programme = libelleValeur(parametres.programmes, signal.programmeId, i18n.language);
        const lieu = codeInstallation(installations, signal.installationId);
        return (
          <li key={`${signal.programmeId}-${signal.installationId}`}>
            <p>{t("eclosion.signal.description", { nombre: signal.cas.length, programme, installation: lieu, jours: signal.fenetreJours })}</p>
            <button type="button" onClick={() => onInvestiguer(signal)}>{t("eclosion.signal.investiguer", { programme, installation: lieu })}</button>
          </li>
        );
      })}
    </ul>
    </NavigationListe>
  );
}

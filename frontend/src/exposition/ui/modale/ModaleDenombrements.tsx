import type { SyntheticEvent } from "react";
import { useTranslation } from "react-i18next";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { valeurDuChamp } from "../../../commun/ui/composant/ChampFormulaire";
import { ChampSelection } from "../../../commun/ui/composant/ChampSelection";
import { ModaleDialogue } from "../../../commun/ui/composant/ModaleDialogue";
import { useDefinirDenombrements } from "../../application/cas-utilisation/useCommandesExposition";
import type { Denombrement, ModeDenombrement, ParametresExposition } from "../../domaine/modele/Exposition";
import { libelleValeur } from "../../domaine/regle/libelleValeur";

const MODES: readonly ModeDenombrement[] = ["JOURS", "EVENEMENTS"];

/** Mode de dénombrement de chaque type en vigueur (règle 3) ; « non dénombré » retire le type des dénominateurs. */
export function ModaleDenombrements({ parametres, onFermer }: { readonly parametres: ParametresExposition; readonly onFermer: () => void }) {
  const { t, i18n } = useTranslation();
  const definition = useDefinirDenombrements();
  const types = parametres.types.filter((type) => type.estEnVigueur);
  const soumettre = (evenement: SyntheticEvent<HTMLFormElement>) => {
    evenement.preventDefault();
    const donnees = new FormData(evenement.currentTarget);
    const choisis: Denombrement[] = types.flatMap((type) => {
      const mode = MODES.find((candidat) => candidat === valeurDuChamp(donnees, `mode-${type.id}`));
      return mode === undefined ? [] : [{ typeId: type.id, mode }];
    });
    definition.mutate(choisis, { onSuccess: onFermer });
  };
  return (
    <ModaleDialogue titre={t("exposition.parametres.modes")} onFermer={onFermer}>
      {definition.isError && <AlerteErreur erreur={definition.error} />}
      {types.length === 0 ? <p>{t("exposition.parametres.aucunType")}</p> : (
        <form onSubmit={soumettre} noValidate>
          {types.map((type) => (
            <ChampSelection key={type.id} libelle={libelleValeur(parametres.types, type.id, i18n.language)} nom={`mode-${type.id}`}
              optionVide={t("exposition.mode.aucun")} options={MODES.map((mode) => ({ valeur: mode, libelle: t(`exposition.mode.${mode}`) }))}
              valeurInitiale={parametres.denombrements.find((denombrement) => denombrement.typeId === type.id)?.mode ?? ""}
              erreur={definition.error} />
          ))}
          <button type="submit" disabled={definition.isPending}>{t("exposition.parametres.enregistrerModes")}</button>
        </form>
      )}
    </ModaleDialogue>
  );
}

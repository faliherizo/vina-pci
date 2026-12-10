import { useId, type SyntheticEvent } from "react";
import { useTranslation } from "react-i18next";
import { valeurDuChamp } from "../../../commun/ui/composant/ChampFormulaire";
import { ChampSelection } from "../../../commun/ui/composant/ChampSelection";
import type { FiltresRegistre, StatutLocataire } from "../../domaine/modele/Locataire";

const STATUTS: readonly StatutLocataire[] = ["ACTIF", "SUSPENDU"];

interface Proprietes {
  readonly filtres: FiltresRegistre;
  readonly onFiltrer: (filtres: FiltresRegistre) => void;
}

/** Filtres du registre (ST-65, CA-6) : texte cherché dans le code ou le nom, statut ; appliqués côté serveur à la soumission. */
export function FormulaireFiltresRegistre({ filtres, onFiltrer }: Proprietes) {
  const { t } = useTranslation();
  const id = useId();
  const filtrer = (evenement: SyntheticEvent<HTMLFormElement>) => {
    evenement.preventDefault();
    const donnees = new FormData(evenement.currentTarget);
    const statut = valeurDuChamp(donnees, "statut");
    onFiltrer({ recherche: valeurDuChamp(donnees, "recherche"), statut: STATUTS.find((candidat) => candidat === statut) ?? null });
  };
  return (
    <form className="filtres" role="search" aria-label={t("plateforme.filtres.titre")} onSubmit={filtrer} noValidate>
      <div className="champ">
        <label htmlFor={id}>{t("plateforme.filtres.recherche")}</label>
        <input id={id} name="recherche" type="search" defaultValue={filtres.recherche} />
      </div>
      <ChampSelection libelle={t("plateforme.champs.statut")} nom="statut" erreur={null} optionVide={t("plateforme.filtres.tous")}
        valeurInitiale={filtres.statut ?? ""} options={STATUTS.map((statut) => ({ valeur: statut, libelle: t(`plateforme.statuts.${statut}`) }))} />
      <div className="actions">
        <button type="submit" className="principal">{t("plateforme.filtres.appliquer")}</button>
      </div>
    </form>
  );
}

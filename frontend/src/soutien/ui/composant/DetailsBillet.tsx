import type { ReactNode } from "react";
import { useTranslation } from "react-i18next";
import type { Billet } from "../../domaine/modele/Billet";
import { Echeance, LibellePriorite, LibelleStatut } from "./LibellesBillet";
import { useFormatMoment } from "./useFormatMoment";

type Ligne = readonly [string, ReactNode];

interface Proprietes {
  readonly billet: Billet;
  /** Tenant et demandeur : lus par l'éditeur seulement. */
  readonly avecOrigine: boolean;
}

/** Métadonnées et échéances de l'annexe 5 du billet (ST-68, CA-2). */
export function DetailsBillet({ billet, avecOrigine }: Proprietes) {
  const { t } = useTranslation();
  const moment = useFormatMoment();
  const origine: readonly Ligne[] = [[t("soutien.details.tenant"), billet.locataireCode ?? "—"], [t("soutien.details.demandeur"), billet.demandeur]];
  const lignes: readonly Ligne[] = [
    ...(avecOrigine ? origine : []),
    [t("soutien.details.priorite"), <LibellePriorite key="p" priorite={billet.priorite} />],
    [t("soutien.details.statut"), <LibelleStatut key="s" statut={billet.statut} />],
    [t("soutien.details.ecran"), billet.ecran],
    [t("soutien.details.creeLe"), moment(billet.creeLe)],
    [t("soutien.details.echeance"), <Echeance key="e" moment={moment(billet.echeance)} estEnRetard={billet.estEnRetard} />],
    [t("soutien.details.echeancePriseEnCharge"), moment(billet.echeancePriseEnCharge)],
    [t("soutien.details.echeanceResolution"), moment(billet.echeanceResolution)],
    [t("soutien.details.prisEnChargeLe"), moment(billet.prisEnChargeLe)],
    [t("soutien.details.resoluLe"), moment(billet.resoluLe)],
  ];
  return (
    <section aria-labelledby="titre-details">
      <h2 id="titre-details">{billet.titre}</h2>
      <p className="texte-message">{billet.description}</p>
      <dl className="details-billet">
        {lignes.map(([terme, valeur]) => <div key={terme}><dt>{terme}</dt><dd>{valeur}</dd></div>)}
      </dl>
    </section>
  );
}

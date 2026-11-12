import { useState } from "react";
import { useTranslation } from "react-i18next";
import { libelleTraduit } from "../../../commun/domaine/regle/libelleTraduit";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { useParametresEclosion } from "../../application/cas-utilisation/useLecturesEclosion";
import type { ParametresEclosion } from "../../domaine/modele/Eclosion";
import { libelleValeur } from "../../domaine/regle/libelleValeur";
import { ModaleParametresEclosion, ROLES_CATALOGUES } from "../modale/ModaleParametresEclosion";
import { ModaleReglesSignal } from "../modale/ModaleReglesSignal";

function Designations({ parametres }: { readonly parametres: ParametresEclosion }) {
  const { t, i18n } = useTranslation();
  const nom = (id: string | null) => {
    const catalogue = parametres.catalogues.find((candidat) => candidat.id === id);
    return catalogue === undefined ? t("eclosion.aucun") : `${catalogue.code} — ${libelleTraduit(catalogue.libelles, i18n.language, catalogue.code)}`;
  };
  return (
    <dl>
      {ROLES_CATALOGUES.map(([champ, role]) => (
        <div key={champ}><dt>{t(`eclosion.parametres.catalogue.${role}`)}</dt><dd>{nom(parametres[champ])}</dd></div>
      ))}
    </dl>
  );
}

function Regles({ parametres }: { readonly parametres: ParametresEclosion }) {
  const { t, i18n } = useTranslation();
  if (parametres.regles.length === 0) return <p>{t("eclosion.signal.aucuneRegle")}</p>;
  return (
    <ul>
      {parametres.regles.map((regle) => (
        <li key={regle.programmeId}>{t("eclosion.signal.regle", { programme: libelleValeur(parametres.programmes, regle.programmeId,
          i18n.language), seuil: regle.seuil, jours: regle.fenetreJours })}</li>
      ))}
    </ul>
  );
}

/** Paramètres des éclosions (ST-06) : catalogues désignés et règles de signal de regroupement du tenant. */
export function PageParametresEclosion() {
  const { t } = useTranslation();
  const parametres = useParametresEclosion();
  const [modale, setModale] = useState<"catalogues" | "regles" | null>(null);
  return (
    <main>
      <h1>{t("eclosion.parametres.titre")}</h1>
      <p>{t("eclosion.parametres.explication")}</p>
      {parametres.isPending && <p role="status">{t("commun.chargement")}</p>}
      {parametres.isError && <AlerteErreur erreur={parametres.error} />}
      {parametres.data !== undefined && (
        <>
          <Designations parametres={parametres.data} />
          <button type="button" onClick={() => setModale("catalogues")}>{t("eclosion.parametres.modifier")}</button>
          <h2>{t("eclosion.signal.regles")}</h2>
          <Regles parametres={parametres.data} />
          <button type="button" onClick={() => setModale("regles")}>{t("eclosion.signal.modifier")}</button>
          {modale === "catalogues" && <ModaleParametresEclosion parametres={parametres.data} onFermer={() => setModale(null)} />}
          {modale === "regles" && <ModaleReglesSignal parametres={parametres.data} onFermer={() => setModale(null)} />}
        </>
      )}
    </main>
  );
}

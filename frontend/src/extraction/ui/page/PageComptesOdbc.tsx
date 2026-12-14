import { useState } from "react";
import { useTranslation } from "react-i18next";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { useComptesOdbc } from "../../application/cas-utilisation/useComptesOdbc";
import type { CompteOdbc } from "../../domaine/modele/CompteOdbc";
import { TableauComptesOdbc } from "../composant/TableauComptesOdbc";
import { ModaleCreationCompteOdbc } from "../modale/ModaleCreationCompteOdbc";
import { ModaleRenouvellementCompteOdbc } from "../modale/ModaleRenouvellementCompteOdbc";
import { ModaleRevocationCompteOdbc } from "../modale/ModaleRevocationCompteOdbc";

/**
 * Comptes ODBC du tenant (ST-74, ADR 0064, B.2.5, UI-102) : Excel ou Power BI se relient par ODBC au schéma de rapports dé-identifié,
 * en lecture seule et pour le seul tenant. La liste est bornée par le plafond, donc non paginée.
 */
export function PageComptesOdbc() {
  const { t } = useTranslation();
  const [estEnCreation, setEstEnCreation] = useState(false);
  const [aRenouveler, setARenouveler] = useState<CompteOdbc | null>(null);
  const [aRevoquer, setARevoquer] = useState<CompteOdbc | null>(null);
  const comptes = useComptesOdbc();
  const donnees = comptes.data;
  const estAuPlafond = donnees !== undefined && donnees.comptes.length >= donnees.plafond;
  return (
    <main>
      <h1>{t("comptesOdbc.titre")}</h1>
      <p>{t("comptesOdbc.explication")}</p>
      {comptes.isPending && <p role="status">{t("commun.chargement")}</p>}
      {comptes.isError && <AlerteErreur erreur={comptes.error} />}
      {donnees !== undefined && (
        <>
          <dl>
            <dt>{t("comptesOdbc.point.hote")}</dt><dd>{donnees.pointAcces.hote}</dd>
            <dt>{t("comptesOdbc.point.port")}</dt><dd>{donnees.pointAcces.port}</dd>
            <dt>{t("comptesOdbc.point.base")}</dt><dd>{donnees.pointAcces.base}</dd>
            <dt>{t("comptesOdbc.point.schema")}</dt><dd>{donnees.pointAcces.schema}</dd>
          </dl>
          <p className="actions">
            <button type="button" disabled={estAuPlafond} onClick={() => setEstEnCreation(true)}>{t("comptesOdbc.creer")}</button>
          </p>
          {estAuPlafond && <p>{t("comptesOdbc.plafond", { plafond: donnees.plafond })}</p>}
          {donnees.comptes.length === 0
            ? <p>{t("comptesOdbc.aucun")}</p>
            : <TableauComptesOdbc comptes={donnees.comptes} onRenouveler={setARenouveler} onRevoquer={setARevoquer} />}
          {estEnCreation && <ModaleCreationCompteOdbc pointAcces={donnees.pointAcces} onFermer={() => setEstEnCreation(false)} />}
          {aRenouveler !== null && (
            <ModaleRenouvellementCompteOdbc compte={aRenouveler} pointAcces={donnees.pointAcces} onFermer={() => setARenouveler(null)} />
          )}
        </>
      )}
      {aRevoquer !== null && <ModaleRevocationCompteOdbc compte={aRevoquer} onFermer={() => setARevoquer(null)} />}
    </main>
  );
}

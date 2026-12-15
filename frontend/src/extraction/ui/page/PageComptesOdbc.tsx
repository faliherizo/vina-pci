import { useState } from "react";
import { useTranslation } from "react-i18next";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { useComptesOdbc } from "../../application/cas-utilisation/useComptesOdbc";
import type { CompteOdbc } from "../../domaine/modele/CompteOdbc";
import { ActionsComptesOdbc } from "../composant/ActionsComptesOdbc";
import { PointAccesOdbcDetails } from "../composant/PointAccesOdbcDetails";
import { TableauComptesOdbc } from "../composant/TableauComptesOdbc";
import { ModaleCreationCompteOdbc } from "../modale/ModaleCreationCompteOdbc";
import { ModaleRattachementEntra } from "../modale/ModaleRattachementEntra";
import { ModaleRenouvellementCompteOdbc } from "../modale/ModaleRenouvellementCompteOdbc";
import { ModaleRevocationCompteOdbc } from "../modale/ModaleRevocationCompteOdbc";

/**
 * Comptes ODBC du tenant (ST-74, ADR 0064, B.2.5, UI-102) : Excel ou Power BI se relient par ODBC au schéma de rapports dé-identifié,
 * en lecture seule et pour le seul tenant. La liste est bornée par le plafond, donc non paginée. Les gestes offerts suivent les modes de
 * l'installation (ST-77) : compte à mot de passe, identité Entra ID rattachée, ou les deux.
 */
export function PageComptesOdbc() {
  const { t } = useTranslation();
  const [estEnCreation, setEstEnCreation] = useState(false);
  const [estEnRattachement, setEstEnRattachement] = useState(false);
  const [aRenouveler, setARenouveler] = useState<CompteOdbc | null>(null);
  const [aRevoquer, setARevoquer] = useState<CompteOdbc | null>(null);
  const comptes = useComptesOdbc();
  const donnees = comptes.data;
  return (
    <main>
      <h1>{t("comptesOdbc.titre")}</h1>
      <p>{t("comptesOdbc.explication")}</p>
      {comptes.isPending && <p role="status">{t("commun.chargement")}</p>}
      {comptes.isError && <AlerteErreur erreur={comptes.error} />}
      {donnees !== undefined && (
        <>
          <PointAccesOdbcDetails pointAcces={donnees.pointAcces} />
          <ActionsComptesOdbc donnees={donnees} onCreer={() => setEstEnCreation(true)} onRattacher={() => setEstEnRattachement(true)} />
          {donnees.comptes.length === 0
            ? <p>{t("comptesOdbc.aucun")}</p>
            : <TableauComptesOdbc comptes={donnees.comptes} onRenouveler={setARenouveler} onRevoquer={setARevoquer} />}
          {estEnRattachement && <ModaleRattachementEntra pointAcces={donnees.pointAcces} onFermer={() => setEstEnRattachement(false)} />}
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

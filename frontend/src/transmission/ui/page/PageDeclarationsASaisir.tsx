import { useState } from "react";
import { useTranslation } from "react-i18next";
import { SectionDeclarations } from "../composant/SectionDeclarations";
import { ModaleConfirmationSaisie } from "../modale/ModaleConfirmationSaisie";

/**
 * Déclarations SI-SPIN à saisir à la main (ST-76, UI-99, réponses E-115 et E-117) : tant que l'interface n'est pas en service, la
 * conseillère reporte chaque déclaration dans SI-SPIN puis la marque saisie ; aucune n'est oubliée ni saisie deux fois. Les
 * déclarations refusées par SI-SPIN (en exception) se saisissent de la même façon.
 */
export function PageDeclarationsASaisir() {
  const { t } = useTranslation();
  const [aConfirmer, setAConfirmer] = useState<string | null>(null);
  return (
    <main>
      <h1>{t("transmission.aSaisir.titre")}</h1>
      <p>{t("transmission.aSaisir.explication")}</p>
      <SectionDeclarations statut="A_SAISIR" onSaisir={setAConfirmer} />
      <SectionDeclarations statut="EXCEPTION" onSaisir={setAConfirmer} />
      {aConfirmer !== null && <ModaleConfirmationSaisie transmission={aConfirmer} onFermer={() => { setAConfirmer(null); }} />}
    </main>
  );
}

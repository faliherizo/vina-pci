import { useState } from "react";
import { useTranslation } from "react-i18next";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { Pagination } from "../../../commun/ui/composant/Pagination";
import { useChangerEtat } from "../../application/cas-utilisation/useCommandesAcces";
import { useUtilisateurs } from "../../application/cas-utilisation/useLecturesAcces";
import type { Role, Utilisateur } from "../../domaine/modele/Acces";
import { ListeRoles } from "../composant/ListeRoles";
import { TableauUtilisateurs } from "../composant/TableauUtilisateurs";
import { ModaleIdentites } from "../modale/ModaleIdentites";
import { SectionSession } from "../composant/SectionSession";
import { ModaleAttributions } from "../modale/ModaleAttributions";
import { ModaleModifierRole } from "../modale/ModaleModifierRole";
import { ModaleNouveauRole } from "../modale/ModaleNouveauRole";
import { ModaleRetirerRole } from "../modale/ModaleRetirerRole";
import { ModaleNouvelUtilisateur } from "../modale/ModaleNouvelUtilisateur";

type Modale = { readonly nature: "role" } | { readonly nature: "utilisateur" }
  | { readonly nature: "modifier-role" | "retirer-role"; readonly role: Role }
  | { readonly nature: "acces" | "identites"; readonly utilisateur: Utilisateur };

function ModaleCourante({ modale, onFermer }: { readonly modale: Modale; readonly onFermer: () => void }) {
  switch (modale.nature) {
    case "role":
      return <ModaleNouveauRole onFermer={onFermer} />;
    case "modifier-role":
      return <ModaleModifierRole role={modale.role} onFermer={onFermer} />;
    case "retirer-role":
      return <ModaleRetirerRole role={modale.role} onFermer={onFermer} />;
    case "utilisateur":
      return <ModaleNouvelUtilisateur onFermer={onFermer} />;
    case "acces":
      return <ModaleAttributions utilisateur={modale.utilisateur} onFermer={onFermer} />;
    case "identites":
      return <ModaleIdentites utilisateur={modale.utilisateur} onFermer={onFermer} />;
  }
}

/** Utilisateurs paginés côté serveur, avec leurs actions. */
function ListeUtilisateurs({ onAcces, onIdentites }: { readonly onAcces: (utilisateur: Utilisateur) => void;
  readonly onIdentites: (utilisateur: Utilisateur) => void; }) {
  const { t } = useTranslation();
  const [page, setPage] = useState(1);
  const utilisateurs = useUtilisateurs(page);
  const etat = useChangerEtat();
  if (utilisateurs.isPending) return <p role="status">{t("commun.chargement")}</p>;
  if (utilisateurs.isError) return <AlerteErreur erreur={utilisateurs.error} />;
  if (utilisateurs.data.elements.length === 0) return <p>{t("identite.utilisateurs.aucun")}</p>;
  return (
    <>
      {etat.isError && <AlerteErreur erreur={etat.error} />}
      <TableauUtilisateurs utilisateurs={utilisateurs.data.elements} onAcces={onAcces} onIdentites={onIdentites}
        onChangerEtat={(utilisateur) => etat.mutate({ utilisateur: utilisateur.id, actif: !utilisateur.estActif })} />
      <Pagination libelle={t("identite.utilisateurs.titre")} page={utilisateurs.data.page} totalPages={utilisateurs.data.totalPages} onChanger={setPage} />
    </>
  );
}

/** Administration des accès du tenant (MT-07, UI-14 / UI-27) : rôles, utilisateurs, attributions. */
export function PageAcces() {
  const { t } = useTranslation();
  const [modale, setModale] = useState<Modale | null>(null);
  return (
    <main>
      <h1>{t("identite.titre")}</h1>
      <section aria-labelledby="titre-roles">
        <h2 id="titre-roles">{t("identite.roles.titre")}</h2>
        <button type="button" onClick={() => setModale({ nature: "role" })}>{t("identite.roles.nouveau")}</button>
        <ListeRoles onModifier={(role) => setModale({ nature: "modifier-role", role })}
          onRetirer={(role) => setModale({ nature: "retirer-role", role })} />
      </section>
      <section aria-labelledby="titre-utilisateurs">
        <h2 id="titre-utilisateurs">{t("identite.utilisateurs.titre")}</h2>
        <button type="button" onClick={() => setModale({ nature: "utilisateur" })}>{t("identite.utilisateurs.nouveau")}</button>
        <ListeUtilisateurs onAcces={(utilisateur) => setModale({ nature: "acces", utilisateur })}
          onIdentites={(utilisateur) => setModale({ nature: "identites", utilisateur })} />
      </section>
      <SectionSession />
      {modale !== null && <ModaleCourante modale={modale} onFermer={() => setModale(null)} />}
    </main>
  );
}

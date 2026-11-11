import { useTranslation } from "react-i18next";
import { useParams } from "react-router";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { useSejours } from "../../application/cas-utilisation/useSejours";
import type { Mouvement, Sejour } from "../../domaine/modele/Parcours";

function LigneMouvement({ mouvement }: { readonly mouvement: Mouvement }) {
  const { t, i18n } = useTranslation();
  const date = new Intl.DateTimeFormat(i18n.language, { dateStyle: "short", timeStyle: "short" });
  return (
    <li>
      {`${date.format(new Date(mouvement.debut))} · ${t(`parcours.nature.${mouvement.nature}`)} · ${mouvement.unite}`}
      {mouvement.annuleLe !== null && (
        <strong>{` — ${t("parcours.annule", { moment: date.format(new Date(mouvement.annuleLe)) })}`}</strong>
      )}
    </li>
  );
}

function CarteSejour({ sejour }: { readonly sejour: Sejour }) {
  const { t } = useTranslation();
  return (
    <article aria-labelledby={`sejour-${sejour.id}`}>
      <h4 id={`sejour-${sejour.id}`}>{`${sejour.installation} · ${t("parcours.visite", { numero: sejour.numeroVisite })}`}</h4>
      <p>{sejour.uniteCourante === null ? t("parcours.sorti") : t("parcours.present", { unite: sejour.uniteCourante })}</p>
      <ol>{sejour.mouvements.map((mouvement) => <LigneMouvement key={`${mouvement.nature}-${mouvement.debut}`} mouvement={mouvement} />)}</ol>
    </article>
  );
}

/** Parcours du patient (ST-04, UI-36) : séjours des installations visibles, mouvements dans l'ordre, annulations marquées. */
export function SectionParcours() {
  const { t } = useTranslation();
  const { id = "" } = useParams();
  const sejours = useSejours(id);
  return (
    <section aria-labelledby="titre-parcours">
      <h3 id="titre-parcours">{t("parcours.titre")}</h3>
      {sejours.isPending && <p role="status">{t("commun.chargement")}</p>}
      {sejours.isError && <AlerteErreur erreur={sejours.error} />}
      {sejours.data?.length === 0 && <p>{t("parcours.aucun")}</p>}
      {sejours.data?.map((sejour) => <CarteSejour key={sejour.id} sejour={sejour} />)}
    </section>
  );
}

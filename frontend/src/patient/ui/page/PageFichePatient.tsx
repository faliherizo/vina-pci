import { useState, type ReactNode } from "react";
import { useTranslation } from "react-i18next";
import { useParams } from "react-router";
import { AlerteErreur } from "../../../commun/ui/composant/AlerteErreur";
import { useFichePatient } from "../../application/cas-utilisation/useFichePatient";
import { useLibellesTypes } from "../../application/cas-utilisation/useLibellesTypes";
import { FusionsDossiers } from "../composant/FusionsDossiers";
import { ListeIdentifiants } from "../composant/ListeIdentifiants";
import { SexePatient } from "../composant/SexePatient";
import { ModaleDefusion } from "../modale/ModaleDefusion";
import { ModaleDemasquage } from "../modale/ModaleDemasquage";

interface Selection {
  readonly identifiant: string;
  readonly libelle: string;
}

interface Proprietes {
  /** Sections d'autres modules (parcours, précautions…), composées par les routes : un module n'en importe jamais un autre. */
  readonly complements?: ReactNode;
}

/** Fiche patient (UI-32, UI-36) : état civil, identifiants masqués, démasquage audité, fusions de dossiers (ST-38), sections composées. */
export function PageFichePatient({ complements }: Proprietes) {
  const { t } = useTranslation();
  const { id = "" } = useParams();
  const fiche = useFichePatient(id);
  const types = useLibellesTypes();
  const [selection, setSelection] = useState<Selection | null>(null);
  const [defusion, setDefusion] = useState<string | null>(null);
  return (
    <main>
      <h1>{t("patient.fiche.titre")}</h1>
      {fiche.isPending && <p role="status">{t("commun.chargement")}</p>}
      {fiche.isError && <AlerteErreur erreur={fiche.error} />}
      {fiche.data !== undefined && (
        <>
          <h2>{`${fiche.data.prenom} ${fiche.data.nom}`}</h2>
          <p>{`${t("patient.colonne.dateNaissance")} : ${fiche.data.dateNaissance}`}</p>
          <SexePatient sexeId={fiche.data.sexeId} />
          <h3>{t("patient.fiche.identifiants")}</h3>
          <ListeIdentifiants identifiants={fiche.data.identifiants} types={types.data ?? []}
            onAfficher={(identifiant, libelle) => setSelection({ identifiant: identifiant.id, libelle })} />
          <FusionsDossiers patient={id} onDefaire={setDefusion} />
          {complements}
        </>
      )}
      {defusion !== null && <ModaleDefusion patient={id} fusion={defusion} onFermer={() => setDefusion(null)} />}
      {selection !== null && (
        <ModaleDemasquage patient={id} identifiant={selection.identifiant} libelle={selection.libelle}
          onFermer={() => setSelection(null)} />
      )}
    </main>
  );
}

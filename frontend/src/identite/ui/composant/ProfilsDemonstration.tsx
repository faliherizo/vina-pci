import { useTranslation } from "react-i18next";
import { libelleTraduit } from "../../../commun/domaine/regle/libelleTraduit";
import type { ProfilConnexion } from "../../domaine/modele/Connexion";
import { IconeConnexion } from "./IconeConnexion";

interface Proprietes {
  readonly profils: readonly ProfilConnexion[];
  readonly estEnCours: boolean;
  readonly choisir: (code: string) => void;
}

/**
 * Profils de démonstration (ADR 0018, profil local seulement) en grille de cartes : une carte par profil, cible ≥ 44 px, nom
 * accessible = libellé du profil dans la langue de l'interface (ST-66).
 */
export function ProfilsDemonstration({ profils, estEnCours, choisir }: Proprietes) {
  const { t, i18n } = useTranslation();
  return (
    <section aria-labelledby="titre-profils" className="connexion-profils">
      <h2 id="titre-profils">{t("connexion.profils")}</h2>
      <p>{t("connexion.explication")}</p>
      <ul className="profils-connexion">
        {profils.map((profil) => (
          <li key={profil.code}>
            <button type="button" disabled={estEnCours} onClick={() => { choisir(profil.code); }}>
              <IconeConnexion forme="profil" />
              <span>{libelleTraduit(profil.libelles, i18n.language, profil.code)}</span>
            </button>
          </li>
        ))}
      </ul>
    </section>
  );
}

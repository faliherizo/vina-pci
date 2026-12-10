export type FormeIcone = "plateforme" | "surveillance" | "alertes" | "securite" | "isolation" | "profil" | "avis";

/** Tracés au trait (grille de 24 px), dessinés de la couleur du texte : l'icône suit le thème sans couleur propre. */
const TRACES: Readonly<Record<FormeIcone, readonly string[]>> = {
  plateforme: ["M12 3l7 3v5c0 4.5-3 8.5-7 10-4-1.5-7-5.5-7-10V6l7-3z", "M12 8v6M9 11h6"],
  surveillance: ["M3 12h4l2-5 4 10 2-5h6"],
  alertes: ["M6 16v-5a6 6 0 0 1 12 0v5l2 2H4l2-2z", "M10 20a2 2 0 0 0 4 0"],
  securite: ["M6 11h12v9H6z", "M9 11V8a3 3 0 0 1 6 0v3"],
  isolation: ["M4 21V4h9v17", "M13 9h7v12", "M3 21h18", "M7 8h3M7 12h3M7 16h3"],
  profil: ["M12 12a4 4 0 1 0 0-8 4 4 0 0 0 0 8z", "M4 21a8 8 0 0 1 16 0"],
  avis: ["M12 3a9 9 0 1 0 0 18 9 9 0 0 0 0-18z", "M12 11v6M12 7v1"],
};

/**
 * Icône décorative de la page Connexion (ST-66) : SVG en ligne, jamais téléchargé ; masquée des technologies d'assistance, le texte
 * voisin porte toujours l'information (1.1.1, 1.4.1).
 */
export function IconeConnexion({ forme }: { readonly forme: FormeIcone }) {
  return (
    <svg className="icone-connexion" viewBox="0 0 24 24" aria-hidden="true" focusable="false">
      {TRACES[forme].map((trace) => <path key={trace} d={trace} />)}
    </svg>
  );
}

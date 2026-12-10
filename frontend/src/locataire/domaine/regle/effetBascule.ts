import type { ModuleLocataire } from "../modele/Locataire";

/** Effet d'une bascule (ST-65, CA-5) : modules désactivés à enregistrer, et modules entraînés en plus de celui choisi. */
export interface EffetBascule {
  readonly inactifs: readonly string[];
  readonly entraines: readonly string[];
}

function fermeture(depart: string, voisins: (code: string) => readonly string[]): ReadonlySet<string> {
  const atteints = new Set<string>([depart]);
  const aVisiter = [depart];
  for (let code = aVisiter.pop(); code !== undefined; code = aVisiter.pop()) {
    for (const voisin of voisins(code)) {
      if (!atteints.has(voisin)) {
        atteints.add(voisin);
        aVisiter.push(voisin);
      }
    }
  }
  return atteints;
}

/**
 * Activer un module active aussi, de proche en proche, les modules qu'il requiert ; le désactiver désactive aussi ceux qui le
 * requièrent (règle du serveur, ADR 0019 : aucun module actif ne dépend d'un module désactivé). Le socle reste toujours actif.
 */
export function effetBascule(modules: readonly ModuleLocataire[], code: string, activer: boolean): EffetBascule {
  const requis = (module: string) => modules.find((candidat) => candidat.code === module)?.dependances ?? [];
  const requerants = (module: string) => modules.filter((candidat) => candidat.dependances.includes(module)).map((candidat) => candidat.code);
  const touches = fermeture(code, activer ? requis : requerants);
  const changes = modules.filter((module) => !module.estSocle && touches.has(module.code) && module.estActif !== activer);
  const inactifs = modules.filter((module) => !module.estSocle)
    .filter((module) => (touches.has(module.code) ? !activer : !module.estActif)).map((module) => module.code);
  return { inactifs, entraines: changes.map((module) => module.code).filter((module) => module !== code).sort() };
}

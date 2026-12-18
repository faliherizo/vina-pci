/** Requête média du navigateur simulée : `changer` imite le passage de l'appareil au mode sombre ou clair. */
export class MediaFactice {
  private readonly ecouteurs = new Set<() => void>();

  constructor(public matches: boolean) {}

  addEventListener(_type: string, ecouteur: () => void): void {
    this.ecouteurs.add(ecouteur);
  }

  removeEventListener(_type: string, ecouteur: () => void): void {
    this.ecouteurs.delete(ecouteur);
  }

  changer(sombre: boolean): void {
    this.matches = sombre;
    this.ecouteurs.forEach((ecouteur) => { ecouteur(); });
  }

  requete(): (requete: string) => MediaQueryList {
    return () => this as unknown as MediaQueryList;
  }
}

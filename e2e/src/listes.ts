import { expect, type Locator, type Page } from "./session";

/** Message d'une liste en cours de chargement (`commun.chargement`). */
const CHARGEMENT = "Chargement…";

/**
 * Restreint une liste référentielle (filtrée et paginée par dix) à l'élément cherché : le champ de filtre n'existe qu'au-delà
 * d'une page, d'où l'attente de la fin du chargement avant de savoir s'il faut l'utiliser.
 */
export async function filtrerListe(page: Page, texte: string, liste?: string): Promise<void> {
  // Une modale <dialog> ouverte rend la page inerte : le champ de filtre n'y serait pas trouvé.
  await expect(page.getByRole("dialog")).toHaveCount(0);
  // Seul un chargement en cours importe : un compte rendu (« 23 préfactures calculées. ») reste affiché, liste chargée.
  await expect(page.getByRole("status").filter({ hasText: CHARGEMENT })).toHaveCount(0);
  // Le champ porte le nom de sa liste (« Filtrer la liste : Taxes… ») ; `liste` choisit parmi plusieurs listes d'un même écran.
  const filtre = page.getByRole("searchbox", { name: liste === undefined ? /^Filtrer la liste/u : `Filtrer la liste : ${liste}` });
  if (await filtre.count() > 0) await filtre.fill(texte);
}

/** Parcourt une liste paginée par l'API (dix par page) jusqu'à l'élément cherché, que des tirs parallèles ont pu repousser. */
export async function allerJusqua(zone: Locator, element: Locator): Promise<void> {
  await expect(zone.page().getByRole("dialog")).toHaveCount(0);
  await expect(zone.getByRole("status")).toHaveCount(0);
  const suivante = zone.getByRole("button", { name: "Page suivante" });
  const position = zone.getByText(/^Page \d+ sur \d+$/);
  // Une liste d'une seule page n'a pas de pagination : rien à parcourir.
  while (await element.count() === 0 && await suivante.count() > 0 && await suivante.isEnabled()) {
    const avant = await position.textContent();
    await suivante.click();
    await expect(position).not.toHaveText(avant ?? "");
  }
}

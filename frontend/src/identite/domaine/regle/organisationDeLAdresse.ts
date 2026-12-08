/** Code d'organisation tel que le registre des tenants l'admet (CodeLocataire côté serveur). */
const CODE_ORGANISATION = /^[a-z0-9][a-z0-9-]{1,39}$/u;

/**
 * Organisation désignée par l'adresse où le client est servi (ST-64, ADR 0058) : `<code>.<domaine des organisations>` désigne
 * l'organisation `<code>`. Le sous-domaine ne fait que choisir le fournisseur proposé à la connexion : le tenant de la session vient
 * toujours du jeton (ADR 0004). Domaine non configuré, adresse hors de ce domaine ou code hors norme : aucune.
 */
export function organisationDeLAdresse(hote: string, domaineOrganisations: string): string | null {
  const domaine = domaineOrganisations.trim().toLowerCase();
  if (domaine === "") return null;
  const suffixe = `.${domaine}`;
  const adresse = hote.toLowerCase();
  if (!adresse.endsWith(suffixe)) return null;
  const code = adresse.slice(0, -suffixe.length);
  return CODE_ORGANISATION.test(code) ? code : null;
}

import { expect, type APIRequestContext } from "@playwright/test";
import { ADRESSE_API, catalogueFixe, designerProgrammes, jeton, valeurDuCatalogue } from "./api";
import { ST02, ST03 } from "./donnees";

export interface Workflow { readonly programme: string; readonly confirme: string; readonly motif: string }

/**
 * Catalogues et workflow identiques à ceux de ST-02 (mêmes codes, même état initial, mêmes transitions) : configurer l'un ne défait
 * jamais l'autre, quel que soit l'ordre d'exécution.
 */
export async function preparerWorkflow(api: APIRequestContext, tenant: string): Promise<Workflow> {
  const autorisation = { Authorization: `Bearer ${jeton(tenant)}` };
  const programmes = await catalogueFixe(api, tenant, ST03.programmes.catalogue.code, ST03.programmes.catalogue.libelle);
  const programme = await valeurDuCatalogue({ api, tenant, catalogue: programmes }, ST02.programme);
  await designerProgrammes(api, tenant, programmes);
  const etats = await catalogueFixe(api, tenant, ST02.catalogues.etats.code, ST02.catalogues.etats.libelle);
  const initial = await valeurDuCatalogue({ api, tenant, catalogue: etats }, ST02.etats.initial);
  const confirme = await valeurDuCatalogue({ api, tenant, catalogue: etats }, ST02.etats.confirme);
  const exclu = await valeurDuCatalogue({ api, tenant, catalogue: etats }, ST02.etats.exclu);
  const motifs = await catalogueFixe(api, tenant, ST02.catalogues.motifs.code, ST02.catalogues.motifs.libelle);
  const motif = await valeurDuCatalogue({ api, tenant, catalogue: motifs }, ST02.motif);
  await api.post(`${ADRESSE_API}/api/v1/surveillance/parametres/workflow/catalogues`, { headers: autorisation,
    data: { catalogueEtatsId: etats, catalogueMotifsId: motifs } });
  const regles = await api.post(`${ADRESSE_API}/api/v1/surveillance/parametres/workflow/regles`, { headers: autorisation,
    data: { etatInitialId: initial, transitions: [{ departId: initial, arriveeId: confirme }, { departId: initial, arriveeId: exclu }] } });
  expect(regles.status()).toBe(204);
  return { programme, confirme, motif };
}

/** Transmissions récentes visant ce cas (les largeurs s'exécutent en parallèle : le total seul ne prouverait rien). */
export async function transmissionsDuCas(api: APIRequestContext, tenant: string, cas: string): Promise<{ statut: string; destination: string; motif: string | null }[]> {
  const reponse = await api.get(`${ADRESSE_API}/api/v1/transmissions?page=1&taille=50`, { headers: { Authorization: `Bearer ${jeton(tenant)}` } });
  return ((await reponse.json()) as { elements: { objet: string; nature: string; statut: string; destination: string; motif: string | null }[] }).elements
    .filter((transmission) => transmission.nature === "CAS" && transmission.objet === cas);
}

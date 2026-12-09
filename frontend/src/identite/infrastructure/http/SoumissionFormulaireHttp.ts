import type { SoumissionOidc } from "./FournisseurIdentiteHttp";

/**
 * Soumission par un formulaire POST caché, ajouté au document puis envoyé : le navigateur quitte l'application pour l'adresse du
 * fournisseur. La CSP doit l'autoriser en `form-action` (même origine, ou origines des fournisseurs des organisations).
 */
export function soumissionFormulaire(document: Document): SoumissionOidc {
  return (adresse, champs) => {
    const formulaire = document.createElement("form");
    formulaire.method = "post";
    formulaire.action = adresse;
    formulaire.hidden = true;
    Object.entries(champs).forEach(([nom, valeur]) => {
      const champ = document.createElement("input");
      champ.type = "hidden";
      champ.name = nom;
      champ.value = valeur;
      formulaire.append(champ);
    });
    document.body.append(formulaire);
    formulaire.submit();
  };
}

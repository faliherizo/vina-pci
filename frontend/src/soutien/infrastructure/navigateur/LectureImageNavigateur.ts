import { ErreurApi } from "../../../commun/domaine/erreur/ErreursApi";

/**
 * Adresse `data:` d'une image reçue de l'API : la politique de sécurité du contenu admet `img-src data:`, pas `blob:`
 * (docker/nginx/pci-en-tetes-securite.conf). Une image reçue mais illisible est rendue comme une erreur à code traduit
 * (réponse 200 au contenu inexploitable).
 */
export function versAdresseDonnees(image: Blob): Promise<string> {
  return new Promise((resoudre, rejeter) => {
    const lecteur = new FileReader();
    // `readAsDataURL` produit toujours un texte.
    lecteur.onload = () => { resoudre(lecteur.result as string); };
    lecteur.onerror = () => { rejeter(new ErreurApi(200, "soutien.capture-illisible")); };
    lecteur.readAsDataURL(image);
  });
}

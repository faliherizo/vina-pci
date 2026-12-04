package ca.vinaitsolution.pci.locataire.application.requete;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

/** Arrêts annoncés au tenant de la session (ST-41, règle 5). */
public record LireArretsEnVigueurRequete(LocataireId locataire) {
}

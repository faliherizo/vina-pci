package ca.vinaitsolution.pci.locataire.application.commande;

import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.locataire.domaine.valeur.PrefactureId;

/** Validation d'une préfacture par l'opératrice (MT-10 c, règle 4). */
public record ValiderPrefactureCommande(PrefactureId prefacture, Acteur acteur) {
}

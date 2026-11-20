package ca.vinaitsolution.pci.configuration.application.commande;

import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

/** Retire le complément d'aide d'un écran (MT-11) ; l'aide de l'éditeur reste. */
public record RetirerComplementAideCommande(LocataireId locataire, String cle, Acteur auteur) {
}

package ca.vinaitsolution.pci.configuration.application.requete;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

/** Complément d'aide d'un écran du tenant. */
public record LireComplementAideRequete(LocataireId locataire, String cle) {
}

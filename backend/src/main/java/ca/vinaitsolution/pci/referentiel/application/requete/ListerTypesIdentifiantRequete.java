package ca.vinaitsolution.pci.referentiel.application.requete;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

public record ListerTypesIdentifiantRequete(LocataireId locataire, boolean actifsSeulement) {
}

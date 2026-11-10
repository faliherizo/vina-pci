package ca.vinaitsolution.pci.referentiel.application.requete;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

public record VerifierIdentifiantRequete(LocataireId locataire, String codeType, String valeurSaisie) {
}

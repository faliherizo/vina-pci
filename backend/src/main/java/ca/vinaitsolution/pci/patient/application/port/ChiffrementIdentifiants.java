package ca.vinaitsolution.pci.patient.application.port;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.patient.domaine.valeur.Empreinte;
import ca.vinaitsolution.pci.patient.domaine.valeur.TypeIdentifiantRef;
import ca.vinaitsolution.pci.patient.domaine.valeur.ValeurChiffree;

/**
 * Protection des valeurs d'identifiant avec les clés du tenant (ADR 0006). Le tenant et le type entrent dans les données
 * authentifiées : une valeur copiée vers un autre tenant ou un autre type ne se déchiffre pas.
 */
public interface ChiffrementIdentifiants {

    ValeurChiffree chiffrer(LocataireId locataire, TypeIdentifiantRef type, String valeurNormalisee);

    Empreinte empreinte(LocataireId locataire, TypeIdentifiantRef type, String valeurNormalisee);

    String dechiffrer(LocataireId locataire, TypeIdentifiantRef type, ValeurChiffree valeur);
}

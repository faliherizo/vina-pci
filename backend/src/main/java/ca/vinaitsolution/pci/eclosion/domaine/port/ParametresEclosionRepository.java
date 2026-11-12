package ca.vinaitsolution.pci.eclosion.domaine.port;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.eclosion.domaine.entite.ParametresEclosion;

public interface ParametresEclosionRepository {

    ParametresEclosion charger(LocataireId locataire);

    void enregistrer(ParametresEclosion parametres);
}

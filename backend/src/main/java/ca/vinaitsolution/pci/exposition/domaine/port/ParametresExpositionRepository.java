package ca.vinaitsolution.pci.exposition.domaine.port;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.exposition.domaine.entite.ParametresExposition;

public interface ParametresExpositionRepository {

    ParametresExposition charger(LocataireId locataire);

    void enregistrer(ParametresExposition parametres);
}

package ca.vinaitsolution.pci.surveillance.domaine.port;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.surveillance.domaine.entite.ParametresSurveillance;

public interface ParametresSurveillanceRepository {

    ParametresSurveillance charger(LocataireId locataire);

    void enregistrer(ParametresSurveillance parametres);
}

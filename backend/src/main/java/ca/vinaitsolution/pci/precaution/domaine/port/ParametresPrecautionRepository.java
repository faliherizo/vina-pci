package ca.vinaitsolution.pci.precaution.domaine.port;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.precaution.domaine.entite.ParametresPrecaution;

public interface ParametresPrecautionRepository {

    /** Les paramètres du tenant ; les paramètres initiaux s'il n'a encore rien désigné. */
    ParametresPrecaution charger(LocataireId locataire);

    void enregistrer(ParametresPrecaution parametres);
}

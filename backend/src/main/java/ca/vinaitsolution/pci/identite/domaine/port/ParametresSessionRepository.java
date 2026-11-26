package ca.vinaitsolution.pci.identite.domaine.port;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.identite.domaine.entite.ParametresSession;

import java.util.Optional;

public interface ParametresSessionRepository {

    void enregistrer(ParametresSession parametres);

    Optional<ParametresSession> charger(LocataireId locataire);
}

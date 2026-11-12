package ca.vinaitsolution.pci.alerte.domaine.port;

import ca.vinaitsolution.pci.alerte.domaine.entite.ParametresAlerte;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

public interface ParametresAlerteRepository {

    ParametresAlerte charger(LocataireId locataire);

    void enregistrer(ParametresAlerte parametres);
}

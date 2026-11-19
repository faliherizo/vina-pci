package ca.vinaitsolution.pci.surveillance.application.requete.gestionnaire;

import ca.vinaitsolution.pci.surveillance.application.requete.LireSeuilNosocomialRequete;
import ca.vinaitsolution.pci.surveillance.domaine.port.ParametresSurveillanceRepository;

import java.util.Optional;

/** Seuil d'acquisition nosocomiale en heures ; absent tant que le tenant ne l'a pas fixé (ST-17). */
public class LireSeuilNosocomialGestionnaire {

    private final ParametresSurveillanceRepository parametres;

    public LireSeuilNosocomialGestionnaire(ParametresSurveillanceRepository parametres) {
        this.parametres = parametres;
    }

    public Optional<Integer> traiter(LireSeuilNosocomialRequete requete) {
        return parametres.charger(requete.locataire()).acquisition().seuilHeures();
    }
}

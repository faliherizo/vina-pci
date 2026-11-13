package ca.vinaitsolution.pci.incident.domaine.port;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.incident.domaine.valeur.SeuilsDetection;

import java.util.Optional;

/** Seuils de détection fixés par le tenant ; absents, ceux de la plateforme s'appliquent. */
public interface SeuilsDetectionRepository {

    Optional<SeuilsDetection> charger(LocataireId locataire);

    void enregistrer(LocataireId locataire, SeuilsDetection seuils);
}

package ca.vinaitsolution.pci.locataire.infrastructure.publication.adaptateur;

import ca.vinaitsolution.pci.commun.application.port.PlafondLicences;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteeLocataire;
import ca.vinaitsolution.pci.locataire.infrastructure.persistance.depot.LocataireDepot;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * Plafond de licences de l'offre du tenant, lu dans la portée du tenant lui-même : la RLS ne lui montre que sa ligne du registre et
 * l'offre qu'elle désigne (ADR 0020). Sans offre ou sans plafond : aucune limite.
 */
@Component
public class PlafondLicencesAdaptateur implements PlafondLicences {

    private final LocataireDepot depot;
    private final PorteeLocataire portee;

    public PlafondLicencesAdaptateur(LocataireDepot depot, PorteeLocataire portee) {
        this.depot = depot;
        this.portee = portee;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Integer> plafond(LocataireId locataire) {
        portee.appliquer(locataire);
        return depot.plafondLicences(locataire.valeur());
    }
}

package ca.vinaitsolution.pci.parcours.infrastructure.persistance.adaptateur;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteeLocataire;
import ca.vinaitsolution.pci.parcours.application.port.PresenceSejours;
import ca.vinaitsolution.pci.parcours.infrastructure.persistance.depot.PatientsJoursDepot;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.UUID;

/** Patients-jours calculés en base (agrégat borné, aucun séjour chargé en mémoire). */
@Repository
public class PresenceSejoursAdaptateur implements PresenceSejours {

    private final PatientsJoursDepot depot;
    private final PorteeLocataire portee;

    public PresenceSejoursAdaptateur(PatientsJoursDepot depot, PorteeLocataire portee) {
        this.depot = depot;
        this.portee = portee;
    }

    @Override
    @Transactional(readOnly = true)
    public long patientsJours(LocataireId locataire, String installationId, LocalDate debut, LocalDate fin) {
        portee.appliquer(locataire);
        return depot.total(locataire.valeur(), new PatientsJoursDepot.Fenetre(UUID.fromString(installationId), debut, fin.plusDays(1)));
    }
}

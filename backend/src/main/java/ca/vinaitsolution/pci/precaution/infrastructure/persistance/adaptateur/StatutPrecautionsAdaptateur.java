package ca.vinaitsolution.pci.precaution.infrastructure.persistance.adaptateur;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteeLocataire;
import ca.vinaitsolution.pci.precaution.application.port.StatutPrecautions;
import ca.vinaitsolution.pci.precaution.infrastructure.persistance.depot.PrecautionDepot;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.UUID;

/** Statut « sous précautions » publié au module integration (ST-51), lu par Spring Data JPA dans la portée du tenant. */
@Repository
public class StatutPrecautionsAdaptateur implements StatutPrecautions {

    private final PrecautionDepot depot;
    private final PorteeLocataire portee;

    public StatutPrecautionsAdaptateur(PrecautionDepot depot, PorteeLocataire portee) {
        this.depot = depot;
        this.portee = portee;
    }

    @Override
    @Transactional(readOnly = true)
    public boolean estSousPrecautionsLe(LocataireId locataire, String patient, LocalDate jour) {
        portee.appliquer(locataire);
        return depot.estActivePendant(locataire.valeur(), UUID.fromString(patient), jour.atStartOfDay(), jour.plusDays(1).atStartOfDay());
    }
}

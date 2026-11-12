package ca.vinaitsolution.pci.surveillance.infrastructure.persistance.adaptateur;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteeLocataire;
import ca.vinaitsolution.pci.surveillance.domaine.entite.ParametresSurveillance;
import ca.vinaitsolution.pci.surveillance.domaine.port.ParametresSurveillanceRepository;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.CatalogueRef;
import ca.vinaitsolution.pci.surveillance.infrastructure.persistance.depot.ParametresSurveillanceDepot;
import ca.vinaitsolution.pci.surveillance.infrastructure.persistance.jpa.ParametresSurveillanceJpa;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Repository
public class ParametresSurveillanceRepositoryAdaptateur implements ParametresSurveillanceRepository {

    private final ParametresSurveillanceDepot depot;
    private final EntityManager entites;
    private final PorteeLocataire portee;

    public ParametresSurveillanceRepositoryAdaptateur(ParametresSurveillanceDepot depot, EntityManager entites,
                                                      PorteeLocataire portee) {
        this.depot = depot;
        this.entites = entites;
        this.portee = portee;
    }

    @Override
    @Transactional(readOnly = true)
    public ParametresSurveillance charger(LocataireId locataire) {
        portee.appliquer(locataire);
        return depot.findById(locataire.valeur())
                .map(jpa -> new ParametresSurveillance(locataire, Optional.ofNullable(jpa.catalogueProgrammesId()).map(CatalogueRef::new)))
                .orElseGet(() -> ParametresSurveillance.initiaux(locataire));
    }

    /** {@code merge} : insère la première désignation du tenant, remplace les suivantes. */
    @Override
    @Transactional
    public void enregistrer(ParametresSurveillance parametres) {
        portee.appliquer(parametres.locataire());
        entites.merge(new ParametresSurveillanceJpa(parametres));
    }
}

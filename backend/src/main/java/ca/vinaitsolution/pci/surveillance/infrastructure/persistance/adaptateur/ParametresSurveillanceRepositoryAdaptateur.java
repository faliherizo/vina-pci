package ca.vinaitsolution.pci.surveillance.infrastructure.persistance.adaptateur;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteeLocataire;
import ca.vinaitsolution.pci.commun.infrastructure.persistance.LigneDuTenant;
import ca.vinaitsolution.pci.surveillance.domaine.entite.ParametresSurveillance;
import ca.vinaitsolution.pci.surveillance.domaine.port.ParametresSurveillanceRepository;
import ca.vinaitsolution.pci.surveillance.infrastructure.persistance.depot.ParametresSurveillanceDepot;
import ca.vinaitsolution.pci.surveillance.infrastructure.persistance.jpa.ParametresSurveillanceJpa;
import ca.vinaitsolution.pci.surveillance.infrastructure.persistance.mappeur.SurveillancePersistanceMappeur;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public class ParametresSurveillanceRepositoryAdaptateur implements ParametresSurveillanceRepository {

    private final ParametresSurveillanceDepot depot;
    private final EntityManager entites;
    private final PorteeLocataire portee;
    private final SurveillancePersistanceMappeur mappeur;

    public ParametresSurveillanceRepositoryAdaptateur(ParametresSurveillanceDepot depot, EntityManager entites,
                                                      PorteeLocataire portee, SurveillancePersistanceMappeur mappeur) {
        this.depot = depot;
        this.entites = entites;
        this.portee = portee;
        this.mappeur = mappeur;
    }

    @Override
    @Transactional(readOnly = true)
    public ParametresSurveillance charger(LocataireId locataire) {
        portee.appliquer(locataire);
        return depot.findById(locataire.valeur()).map(jpa -> mappeur.parametres(locataire, jpa))
                .orElseGet(() -> ParametresSurveillance.initiaux(locataire));
    }

    /** Ligne du tenant créée sans conflit si elle manque, puis remplacée par {@code merge} (aucun doublon en course). */
    @Override
    @Transactional
    public void enregistrer(ParametresSurveillance parametres) {
        portee.appliquer(parametres.locataire());
        LigneDuTenant.creerSiAbsente(entites, ParametresSurveillanceJpa.class, parametres.locataire().valeur());
        entites.merge(mappeur.versJpa(parametres));
    }
}

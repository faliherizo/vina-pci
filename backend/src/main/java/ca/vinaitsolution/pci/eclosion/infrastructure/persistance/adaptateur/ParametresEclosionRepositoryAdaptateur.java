package ca.vinaitsolution.pci.eclosion.infrastructure.persistance.adaptateur;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteeLocataire;
import ca.vinaitsolution.pci.commun.infrastructure.persistance.LigneDuTenant;
import ca.vinaitsolution.pci.eclosion.domaine.entite.ParametresEclosion;
import ca.vinaitsolution.pci.eclosion.domaine.port.ParametresEclosionRepository;
import ca.vinaitsolution.pci.eclosion.infrastructure.persistance.depot.ParametresEclosionDepot;
import ca.vinaitsolution.pci.eclosion.infrastructure.persistance.jpa.ParametresEclosionJpa;
import ca.vinaitsolution.pci.eclosion.infrastructure.persistance.mappeur.EclosionPersistanceMappeur;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public class ParametresEclosionRepositoryAdaptateur implements ParametresEclosionRepository {

    private final ParametresEclosionDepot depot;
    private final EntityManager entites;
    private final PorteeLocataire portee;
    private final EclosionPersistanceMappeur mappeur;

    public ParametresEclosionRepositoryAdaptateur(ParametresEclosionDepot depot, EntityManager entites, PorteeLocataire portee,
                                                  EclosionPersistanceMappeur mappeur) {
        this.depot = depot;
        this.entites = entites;
        this.portee = portee;
        this.mappeur = mappeur;
    }

    @Override
    @Transactional(readOnly = true)
    public ParametresEclosion charger(LocataireId locataire) {
        portee.appliquer(locataire);
        return depot.findById(locataire.valeur()).map(jpa -> mappeur.parametres(locataire, jpa))
                .orElseGet(() -> ParametresEclosion.initiaux(locataire));
    }

    /** {@code merge} : insère les premiers paramètres du tenant, remplace les suivants. */
    @Override
    @Transactional
    public void enregistrer(ParametresEclosion parametres) {
        portee.appliquer(parametres.locataire());
        LigneDuTenant.creerSiAbsente(entites, ParametresEclosionJpa.class, parametres.locataire().valeur());
        entites.merge(mappeur.versJpa(parametres));
    }
}

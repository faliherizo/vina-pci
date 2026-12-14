package ca.vinaitsolution.pci.exposition.infrastructure.persistance.adaptateur;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteeLocataire;
import ca.vinaitsolution.pci.commun.infrastructure.persistance.LigneDuTenant;
import ca.vinaitsolution.pci.exposition.domaine.entite.ParametresExposition;
import ca.vinaitsolution.pci.exposition.domaine.port.ParametresExpositionRepository;
import ca.vinaitsolution.pci.exposition.infrastructure.persistance.depot.ParametresExpositionDepot;
import ca.vinaitsolution.pci.exposition.infrastructure.persistance.jpa.ParametresExpositionJpa;
import ca.vinaitsolution.pci.exposition.infrastructure.persistance.mappeur.ExpositionPersistanceMappeur;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public class ParametresExpositionRepositoryAdaptateur implements ParametresExpositionRepository {

    private final ParametresExpositionDepot depot;
    private final EntityManager entites;
    private final PorteeLocataire portee;
    private final ExpositionPersistanceMappeur mappeur;

    public ParametresExpositionRepositoryAdaptateur(ParametresExpositionDepot depot, EntityManager entites, PorteeLocataire portee,
                                                    ExpositionPersistanceMappeur mappeur) {
        this.depot = depot;
        this.entites = entites;
        this.portee = portee;
        this.mappeur = mappeur;
    }

    @Override
    @Transactional(readOnly = true)
    public ParametresExposition charger(LocataireId locataire) {
        portee.appliquer(locataire);
        return depot.findById(locataire.valeur()).map(jpa -> mappeur.parametres(locataire, jpa))
                .orElseGet(() -> ParametresExposition.initiaux(locataire));
    }

    /** {@code merge} : insère les premiers paramètres du tenant, remplace les suivants. */
    @Override
    @Transactional
    public void enregistrer(ParametresExposition parametres) {
        portee.appliquer(parametres.locataire());
        LigneDuTenant.creerSiAbsente(entites, ParametresExpositionJpa.class, parametres.locataire().valeur());
        entites.merge(mappeur.versJpa(parametres));
    }
}

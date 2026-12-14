package ca.vinaitsolution.pci.alerte.infrastructure.persistance.adaptateur;

import ca.vinaitsolution.pci.alerte.domaine.entite.ParametresAlerte;
import ca.vinaitsolution.pci.alerte.domaine.port.ParametresAlerteRepository;
import ca.vinaitsolution.pci.alerte.infrastructure.persistance.depot.ParametresAlerteDepot;
import ca.vinaitsolution.pci.alerte.infrastructure.persistance.jpa.ParametresAlerteJpa;
import ca.vinaitsolution.pci.alerte.infrastructure.persistance.mappeur.AlertePersistanceMappeur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteeLocataire;
import ca.vinaitsolution.pci.commun.infrastructure.persistance.LigneDuTenant;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public class ParametresAlerteRepositoryAdaptateur implements ParametresAlerteRepository {

    private final ParametresAlerteDepot depot;
    private final EntityManager entites;
    private final PorteeLocataire portee;

    public ParametresAlerteRepositoryAdaptateur(ParametresAlerteDepot depot, EntityManager entites, PorteeLocataire portee) {
        this.depot = depot;
        this.entites = entites;
        this.portee = portee;
    }

    @Override
    @Transactional(readOnly = true)
    public ParametresAlerte charger(LocataireId locataire) {
        portee.appliquer(locataire);
        return depot.findById(locataire.valeur()).map(jpa -> AlertePersistanceMappeur.parametres(locataire, jpa))
                .orElseGet(() -> ParametresAlerte.initiaux(locataire));
    }

    /** {@code merge} : insère la première désignation du tenant, remplace les suivantes. */
    @Override
    @Transactional
    public void enregistrer(ParametresAlerte parametres) {
        portee.appliquer(parametres.locataire());
        LigneDuTenant.creerSiAbsente(entites, ParametresAlerteJpa.class, parametres.locataire().valeur());
        entites.merge(AlertePersistanceMappeur.versJpa(parametres));
    }
}

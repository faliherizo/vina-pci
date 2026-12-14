package ca.vinaitsolution.pci.precaution.infrastructure.persistance.adaptateur;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteeLocataire;
import ca.vinaitsolution.pci.commun.infrastructure.persistance.LigneDuTenant;
import ca.vinaitsolution.pci.precaution.domaine.entite.ParametresPrecaution;
import ca.vinaitsolution.pci.precaution.domaine.port.ParametresPrecautionRepository;
import ca.vinaitsolution.pci.precaution.infrastructure.persistance.depot.ParametresPrecautionDepot;
import ca.vinaitsolution.pci.precaution.infrastructure.persistance.jpa.ParametresPrecautionJpa;
import ca.vinaitsolution.pci.precaution.infrastructure.persistance.mappeur.PrecautionPersistanceMappeur;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public class ParametresPrecautionRepositoryAdaptateur implements ParametresPrecautionRepository {

    private final ParametresPrecautionDepot depot;
    private final EntityManager entites;
    private final PorteeLocataire portee;

    public ParametresPrecautionRepositoryAdaptateur(ParametresPrecautionDepot depot, EntityManager entites,
                                                    PorteeLocataire portee) {
        this.depot = depot;
        this.entites = entites;
        this.portee = portee;
    }

    @Override
    @Transactional(readOnly = true)
    public ParametresPrecaution charger(LocataireId locataire) {
        portee.appliquer(locataire);
        return depot.findById(locataire.valeur()).map(PrecautionPersistanceMappeur::parametres)
                .orElseGet(() -> ParametresPrecaution.initiaux(locataire));
    }

    /** {@code merge} : insère la première désignation du tenant, remplace les suivantes. */
    @Override
    @Transactional
    public void enregistrer(ParametresPrecaution parametres) {
        portee.appliquer(parametres.locataire());
        LigneDuTenant.creerSiAbsente(entites, ParametresPrecautionJpa.class, parametres.locataire().valeur());
        entites.merge(new ParametresPrecautionJpa(parametres));
    }
}

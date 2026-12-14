package ca.vinaitsolution.pci.laboratoire.infrastructure.persistance.adaptateur;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteeLocataire;
import ca.vinaitsolution.pci.commun.infrastructure.persistance.LigneDuTenant;
import ca.vinaitsolution.pci.laboratoire.domaine.entite.ParametresLaboratoire;
import ca.vinaitsolution.pci.laboratoire.domaine.port.ParametresLaboratoireRepository;
import ca.vinaitsolution.pci.laboratoire.infrastructure.persistance.depot.ParametresLaboratoireDepot;
import ca.vinaitsolution.pci.laboratoire.infrastructure.persistance.jpa.ParametresLaboratoireJpa;
import ca.vinaitsolution.pci.laboratoire.infrastructure.persistance.mappeur.LaboratoirePersistanceMappeur;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public class ParametresLaboratoireRepositoryAdaptateur implements ParametresLaboratoireRepository {

    private final ParametresLaboratoireDepot depot;
    private final EntityManager entites;
    private final PorteeLocataire portee;

    public ParametresLaboratoireRepositoryAdaptateur(ParametresLaboratoireDepot depot, EntityManager entites,
                                                     PorteeLocataire portee) {
        this.depot = depot;
        this.entites = entites;
        this.portee = portee;
    }

    @Override
    @Transactional(readOnly = true)
    public ParametresLaboratoire charger(LocataireId locataire) {
        portee.appliquer(locataire);
        return depot.findById(locataire.valeur()).map(LaboratoirePersistanceMappeur::parametres)
                .orElseGet(() -> ParametresLaboratoire.initiaux(locataire));
    }

    /** {@code merge} : insère la première désignation du tenant, remplace les suivantes. */
    @Override
    @Transactional
    public void enregistrer(ParametresLaboratoire parametres) {
        portee.appliquer(parametres.locataire());
        LigneDuTenant.creerSiAbsente(entites, ParametresLaboratoireJpa.class, parametres.locataire().valeur());
        entites.merge(new ParametresLaboratoireJpa(parametres));
    }
}

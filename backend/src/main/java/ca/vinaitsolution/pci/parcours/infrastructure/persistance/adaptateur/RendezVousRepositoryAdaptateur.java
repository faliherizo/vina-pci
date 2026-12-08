package ca.vinaitsolution.pci.parcours.infrastructure.persistance.adaptateur;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteeLocataire;
import ca.vinaitsolution.pci.parcours.domaine.entite.RendezVous;
import ca.vinaitsolution.pci.parcours.domaine.port.RendezVousRepository;
import ca.vinaitsolution.pci.parcours.domaine.valeur.ReferenceRendezVous;
import ca.vinaitsolution.pci.parcours.infrastructure.persistance.depot.RendezVousDepot;
import ca.vinaitsolution.pci.parcours.infrastructure.persistance.jpa.RendezVousJpa;
import ca.vinaitsolution.pci.parcours.infrastructure.persistance.mappeur.RendezVousPersistanceMappeur;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/** Spring Data JPA / Hibernate (ST-51, ADR 0009) dans la portée du tenant. */
@Repository
public class RendezVousRepositoryAdaptateur implements RendezVousRepository {

    private final RendezVousDepot depot;
    private final EntityManager entites;
    private final PorteeLocataire portee;

    public RendezVousRepositoryAdaptateur(RendezVousDepot depot, EntityManager entites, PorteeLocataire portee) {
        this.depot = depot;
        this.entites = entites;
        this.portee = portee;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<RendezVous> parReference(LocataireId locataire, ReferenceRendezVous reference) {
        portee.appliquer(locataire);
        return depot.findByLocataireIdAndSystemeSourceAndIdentifiantSource(locataire.valeur(), reference.systemeSource(),
                reference.identifiant()).map(RendezVousPersistanceMappeur::rendezVous);
    }

    @Override
    @Transactional
    public void ajouter(RendezVous rendezVous) {
        portee.appliquer(rendezVous.locataire());
        entites.persist(new RendezVousJpa(rendezVous));
        entites.flush();
    }

    @Override
    @Transactional
    public void mettreAJour(RendezVous rendezVous) {
        portee.appliquer(rendezVous.locataire());
        entites.merge(new RendezVousJpa(rendezVous));
        entites.flush();
    }
}

package ca.vinaitsolution.pci.mortalite.infrastructure.persistance.adaptateur;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteeLocataire;
import ca.vinaitsolution.pci.mortalite.domaine.entite.Deces;
import ca.vinaitsolution.pci.mortalite.domaine.exception.DecesIntrouvable;
import ca.vinaitsolution.pci.mortalite.domaine.port.DecesRepository;
import ca.vinaitsolution.pci.mortalite.domaine.valeur.DecesId;
import ca.vinaitsolution.pci.mortalite.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.mortalite.infrastructure.persistance.depot.DecesDepot;
import ca.vinaitsolution.pci.mortalite.infrastructure.persistance.jpa.DecesJpa;
import ca.vinaitsolution.pci.mortalite.infrastructure.persistance.mappeur.DecesPersistanceMappeur;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/** Décès du tenant (Spring Data JPA, ADR 0009) ; rien ne se supprime (EF-018). */
@Repository
public class DecesRepositoryAdaptateur implements DecesRepository {

    private final DecesDepot depot;
    private final EntityManager entites;
    private final PorteeLocataire portee;

    public DecesRepositoryAdaptateur(DecesDepot depot, EntityManager entites, PorteeLocataire portee) {
        this.depot = depot;
        this.entites = entites;
        this.portee = portee;
    }

    @Override
    @Transactional
    public void ajouter(Deces deces) {
        portee.appliquer(deces.locataire());
        entites.persist(new DecesJpa(deces));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Deces> charger(LocataireId locataire, DecesId deces) {
        portee.appliquer(locataire);
        return depot.findByLocataireIdAndId(locataire.valeur(), deces.valeur()).map(DecesPersistanceMappeur::deces);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Deces> actif(LocataireId locataire, PatientRef patient) {
        portee.appliquer(locataire);
        return depot.findFirstByLocataireIdAndPatientIdAndRetireLeIsNull(locataire.valeur(), patient.valeur())
                .map(DecesPersistanceMappeur::deces);
    }

    @Override
    @Transactional
    public void mettreAJour(Deces deces) {
        portee.appliquer(deces.locataire());
        depot.findByLocataireIdAndId(deces.locataire().valeur(), deces.id().valeur()).orElseThrow(DecesIntrouvable::new).appliquer(deces);
    }
}

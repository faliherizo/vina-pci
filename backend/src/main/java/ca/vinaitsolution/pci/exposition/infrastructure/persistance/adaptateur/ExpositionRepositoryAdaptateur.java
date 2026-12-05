package ca.vinaitsolution.pci.exposition.infrastructure.persistance.adaptateur;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteeLocataire;
import ca.vinaitsolution.pci.exposition.domaine.entite.Exposition;
import ca.vinaitsolution.pci.exposition.domaine.exception.ExpositionIntrouvable;
import ca.vinaitsolution.pci.exposition.domaine.port.ExpositionRepository;
import ca.vinaitsolution.pci.exposition.domaine.valeur.ExpositionId;
import ca.vinaitsolution.pci.exposition.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.exposition.domaine.valeur.ValeurRef;
import ca.vinaitsolution.pci.exposition.infrastructure.persistance.depot.ExpositionDepot;
import ca.vinaitsolution.pci.exposition.infrastructure.persistance.jpa.ExpositionJpa;
import ca.vinaitsolution.pci.exposition.infrastructure.persistance.mappeur.ExpositionPersistanceMappeur;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

/** Expositions du tenant (Spring Data JPA, ADR 0009) ; rien ne se supprime (EF-018). */
@Repository
public class ExpositionRepositoryAdaptateur implements ExpositionRepository {

    private final ExpositionDepot depot;
    private final EntityManager entites;
    private final PorteeLocataire portee;

    public ExpositionRepositoryAdaptateur(ExpositionDepot depot, EntityManager entites, PorteeLocataire portee) {
        this.depot = depot;
        this.entites = entites;
        this.portee = portee;
    }

    @Override
    @Transactional
    public void ajouter(Exposition exposition) {
        portee.appliquer(exposition.locataire());
        entites.persist(new ExpositionJpa(exposition));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Exposition> charger(LocataireId locataire, ExpositionId exposition) {
        portee.appliquer(locataire);
        return depot.findByLocataireIdAndId(locataire.valeur(), exposition.valeur()).map(ExpositionPersistanceMappeur::exposition);
    }

    @Override
    @Transactional
    public void mettreAJour(Exposition exposition) {
        portee.appliquer(exposition.locataire());
        depot.findByLocataireIdAndId(exposition.locataire().valeur(), exposition.id().valeur()).orElseThrow(ExpositionIntrouvable::new)
                .appliquer(exposition);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existe(LocataireId locataire, PatientRef patient, ValeurRef type, LocalDateTime debut) {
        portee.appliquer(locataire);
        return depot.existsByLocataireIdAndPatientIdAndTypeIdAndDebut(locataire.valeur(), patient.valeur(), type.valeur(), debut);
    }
}

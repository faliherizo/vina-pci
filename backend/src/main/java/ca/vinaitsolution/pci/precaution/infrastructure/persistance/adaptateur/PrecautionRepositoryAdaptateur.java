package ca.vinaitsolution.pci.precaution.infrastructure.persistance.adaptateur;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteeLocataire;
import ca.vinaitsolution.pci.precaution.domaine.entite.Precaution;
import ca.vinaitsolution.pci.precaution.domaine.exception.PrecautionIntrouvable;
import ca.vinaitsolution.pci.precaution.domaine.port.PrecautionRepository;
import ca.vinaitsolution.pci.precaution.domaine.valeur.OriginePrecaution;
import ca.vinaitsolution.pci.precaution.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.precaution.domaine.valeur.PrecautionId;
import ca.vinaitsolution.pci.precaution.domaine.valeur.ValeurRef;
import ca.vinaitsolution.pci.precaution.infrastructure.persistance.depot.PrecautionDepot;
import ca.vinaitsolution.pci.precaution.infrastructure.persistance.jpa.OrigineRepriseJpa;
import ca.vinaitsolution.pci.precaution.infrastructure.persistance.jpa.PrecautionJpa;
import ca.vinaitsolution.pci.precaution.infrastructure.persistance.mappeur.PrecautionPersistanceMappeur;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

/** Spring Data JPA / Hibernate (ADR 0009) dans la portée du tenant. */
@Repository
public class PrecautionRepositoryAdaptateur implements PrecautionRepository {

    private final PrecautionDepot depot;
    private final EntityManager entites;
    private final PorteeLocataire portee;

    public PrecautionRepositoryAdaptateur(PrecautionDepot depot, EntityManager entites, PorteeLocataire portee) {
        this.depot = depot;
        this.entites = entites;
        this.portee = portee;
    }

    @Override
    @Transactional
    public void ajouter(Precaution precaution) {
        portee.appliquer(precaution.locataire());
        entites.persist(new PrecautionJpa(precaution));
    }

    @Override
    @Transactional
    public void annoter(LocataireId locataire, PrecautionId precaution, OriginePrecaution origine) {
        portee.appliquer(locataire);
        depot.findByLocataireIdAndId(locataire.valeur(), precaution.valeur()).orElseThrow(PrecautionIntrouvable::new);
        entites.persist(new OrigineRepriseJpa(locataire.valeur(), precaution.valeur(), origine));
    }

    @Override
    @Transactional
    public void mettreAJour(Precaution precaution) {
        portee.appliquer(precaution.locataire());
        entites.merge(new PrecautionJpa(precaution));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Precaution> charger(LocataireId locataire, PrecautionId id) {
        portee.appliquer(locataire);
        return depot.findByLocataireIdAndId(locataire.valeur(), id.valeur()).map(PrecautionPersistanceMappeur::precaution);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existe(LocataireId locataire, PatientRef patient, ValeurRef type, LocalDateTime debut) {
        portee.appliquer(locataire);
        return depot.existsByLocataireIdAndPatientIdAndTypeIdAndDebut(locataire.valeur(), patient.valeur(), type.valeur(), debut);
    }
}

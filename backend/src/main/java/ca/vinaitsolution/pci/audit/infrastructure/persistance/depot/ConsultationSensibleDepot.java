package ca.vinaitsolution.pci.audit.infrastructure.persistance.depot;

import ca.vinaitsolution.pci.audit.infrastructure.persistance.jpa.ConsultationSensibleJpa;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.UUID;

/** Journal des consultations sensibles ; la portée du tenant est appliquée par l'adaptateur appelant. */
public interface ConsultationSensibleDepot extends JpaRepository<ConsultationSensibleJpa, ConsultationSensibleJpa.Cle>,
        JpaSpecificationExecutor<ConsultationSensibleJpa> {

    /** Activité d'un acteur (ST-12 a) : consultations, patients distincts, première consultation de la période. */
    @Query("SELECT new ca.vinaitsolution.pci.audit.infrastructure.persistance.depot.ConsultationSensibleDepot$Activite("
            + "count(c), count(DISTINCT c.patientId), min(c.horodatage)) FROM ConsultationSensibleJpa c "
            + "WHERE c.locataireId = :locataire AND c.acteur = :acteur AND c.nature = :nature AND c.horodatage >= :depuis")
    Activite activite(@Param("locataire") UUID locataire, @Param("acteur") String acteur, @Param("nature") String nature,
                      @Param("depuis") Instant depuis);

    /** Agrégats de l'activité ; la première consultation est nulle s'il n'y en a aucune. */
    record Activite(long consultations, long patients, Instant premiere) {
    }
}

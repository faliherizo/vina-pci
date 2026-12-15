package ca.vinaitsolution.pci.mortalite.infrastructure.persistance.depot;

import java.util.Collection;
import java.util.List;
import ca.vinaitsolution.pci.mortalite.application.vue.PeriodeDecesVue;
import ca.vinaitsolution.pci.mortalite.infrastructure.persistance.jpa.DecesJpa;
import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

/** Spring Data JPA (ADR 0009) : requêtes toujours filtrées par tenant ; la RLS reste le second rideau. */
public interface DecesDepot extends JpaRepository<DecesJpa, UUID> {

    Optional<DecesJpa> findByLocataireIdAndId(UUID locataireId, UUID id);

    Optional<DecesJpa> findFirstByLocataireIdAndPatientIdAndRetireLeIsNull(UUID locataireId, UUID patientId);

    /** Décès actifs des dossiers donnés : au plus un par dossier (ST-22), donc borné par le nombre de dossiers réunis. */
    List<DecesJpa> findByLocataireIdAndPatientIdInAndRetireLeIsNull(UUID locataireId, Collection<UUID> patientIds);

    /** Décès actifs dont la date tombe dans la période (bornes incluses), du plus récent au plus ancien. */
    String PERIODE = "SELECT d FROM DecesJpa d WHERE d.locataireId = :locataire AND d.retireLe IS NULL"
            + " AND d.dateDeces BETWEEN :#{#periode.debut()} AND :#{#periode.fin()}";
    String ORDRE = " ORDER BY d.dateDeces DESC, d.id";

    @Query(PERIODE + ORDRE)
    List<DecesJpa> periode(@Param("locataire") UUID locataire, @Param("periode") PeriodeDecesVue periode, Limit borne);

    /** Même lecture, restreinte aux installations visibles (ensemble non vide). */
    @Query(PERIODE + " AND d.installationId IN :#{#periode.installations().get()}" + ORDRE)
    List<DecesJpa> periodeDesInstallations(@Param("locataire") UUID locataire, @Param("periode") PeriodeDecesVue periode, Limit borne);

}

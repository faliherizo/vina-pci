package ca.vinaitsolution.pci.eclosion.infrastructure.persistance.depot;

import ca.vinaitsolution.pci.eclosion.infrastructure.persistance.jpa.EclosionJpa;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Collection;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/** Spring Data JPA (ADR 0009) : requêtes toujours filtrées par tenant ; la RLS reste le second rideau. */
public interface EclosionDepot extends JpaRepository<EclosionJpa, UUID> {

    String VISIBLES = "FROM EclosionJpa e WHERE e.locataireId = :locataire AND (:estOuverte = false OR e.fin IS NULL) "
            + "AND EXISTS (SELECT 1 FROM EclosionJpa x JOIN x.lieux l WHERE x.id = e.id AND l.valeur IN :installations)";

    Optional<EclosionJpa> findByLocataireIdAndId(UUID locataireId, UUID id);

    /** Verrou de ligne (SELECT … FOR UPDATE) : la version est comparée sans écriture concurrente possible. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<EclosionJpa> findForUpdateByLocataireIdAndId(UUID locataireId, UUID id);

    boolean existsByLocataireIdAndNumero(UUID locataireId, String numero);

    /** Doublon d'une reprise (ST-50) : par l'index de la contrainte {@code eclosion_numero_uk (locataire_id, numero)}. */
    boolean existsByLocataireIdAndNumeroAndDebut(UUID locataireId, String numero, LocalDate debut);

    Page<EclosionJpa> findByLocataireIdOrderByDebutDescIdAsc(UUID locataireId, Pageable pagination);

    Page<EclosionJpa> findByLocataireIdAndFinIsNullOrderByDebutDescIdAsc(UUID locataireId, Pageable pagination);

    /** Éclosions touchant l'une des installations visibles (portée de lecture, CA-5). */
    @Query(value = "SELECT e " + VISIBLES + " ORDER BY e.debut DESC, e.id", countQuery = "SELECT COUNT(e) " + VISIBLES)
    Page<EclosionJpa> visibles(@Param("locataire") UUID locataire, @Param("installations") Collection<UUID> installations,
                               @Param("estOuverte") boolean estOuverte, Pageable pagination);

    /** Parmi ces cas, ceux rattachés à une éclosion du tenant. */
    @Query("SELECT DISTINCT r.casId FROM EclosionJpa e JOIN e.rattachements r WHERE e.locataireId = :locataire AND r.casId IN :cas")
    Set<UUID> rattaches(@Param("locataire") UUID locataire, @Param("cas") Collection<UUID> cas);
}

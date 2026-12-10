package ca.vinaitsolution.pci.identite.infrastructure.persistance.depot;

import ca.vinaitsolution.pci.identite.infrastructure.persistance.jpa.AttributionJpa;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AttributionDepot extends JpaRepository<AttributionJpa, UUID> {

    Optional<AttributionJpa> findByLocataireIdAndId(UUID locataireId, UUID id);

    List<AttributionJpa> findFirst200ByLocataireIdAndUtilisateurId(UUID locataireId, UUID utilisateurId);

    boolean existsByLocataireIdAndRoleId(UUID locataireId, UUID roleId);

    @Query("SELECT CASE WHEN COUNT(a) > 0 THEN true ELSE false END FROM AttributionJpa a, UtilisateurJpa u"
            + " WHERE u.locataireId = a.locataireId"
            + " AND u.id = a.utilisateurId AND a.locataireId = :locataire AND a.roleId = :role AND u.sujet = :sujet")
    boolean estDetenuPar(@Param("locataire") UUID locataire, @Param("role") UUID role, @Param("sujet") String sujet);
}

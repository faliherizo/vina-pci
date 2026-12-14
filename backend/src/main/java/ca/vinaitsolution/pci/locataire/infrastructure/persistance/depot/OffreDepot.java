package ca.vinaitsolution.pci.locataire.infrastructure.persistance.depot;

import ca.vinaitsolution.pci.locataire.infrastructure.persistance.jpa.OffreJpa;
import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Catalogue des offres ; la portée plateforme est posée par l'adaptateur (ADR 0020). */
public interface OffreDepot extends JpaRepository<OffreJpa, UUID> {

    List<OffreJpa> findAllByOrderByCodeAsc(Limit limite);

    @Query("SELECT COUNT(l) > 0 FROM LocataireJpa l WHERE l.offreId = :offre")
    boolean estAttribuee(@Param("offre") UUID offre);

    @Query("SELECT o FROM OffreJpa o JOIN LocataireJpa l ON l.offreId = o.offreId WHERE l.locataireId = :locataire")
    Optional<OffreJpa> souscritePar(@Param("locataire") UUID locataire);
}

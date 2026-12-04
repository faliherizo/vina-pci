package ca.vinaitsolution.pci.locataire.infrastructure.persistance.depot;

import ca.vinaitsolution.pci.locataire.infrastructure.persistance.jpa.AvisArretJpa;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/** Avis d'arrêt (ST-41) ; la portée (plateforme ou tenant) est posée par l'adaptateur. JPQL seulement (ADR 0039). */
public interface AvisArretDepot extends JpaRepository<AvisArretJpa, UUID> {

    /** Le tenant visé est vérifié ici en plus de la RLS, qui ne montre déjà au tenant que les avis qui le désignent. */
    @Query("SELECT a FROM AvisArretJpa a WHERE a.retireLe IS NULL AND a.publieLe <= :moment AND a.fin > :moment "
            + "AND (a.tousLocataires = TRUE OR :locataire MEMBER OF a.locataires) ORDER BY a.debut, a.avisArretId")
    List<AvisArretJpa> enVigueur(@Param("locataire") UUID locataire, @Param("moment") Instant moment, Pageable borne);
}

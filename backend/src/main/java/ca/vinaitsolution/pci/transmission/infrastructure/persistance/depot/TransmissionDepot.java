package ca.vinaitsolution.pci.transmission.infrastructure.persistance.depot;

import ca.vinaitsolution.pci.transmission.infrastructure.persistance.jpa.TransmissionJpa;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface TransmissionDepot extends JpaRepository<TransmissionJpa, TransmissionJpa.Cle> {

    /** Lot échu, verrouillé : deux instances de l'API ne distribuent jamais la même transmission. */
    @Query(value = "SELECT * FROM transmission.transmission WHERE locataire_id = :locataire AND statut = 'EN_ATTENTE' "
            + "AND prochain_essai <= :maintenant ORDER BY preparee_le, id LIMIT :limite FOR UPDATE SKIP LOCKED", nativeQuery = true)
    List<TransmissionJpa> echues(@Param("locataire") UUID locataire, @Param("maintenant") Instant maintenant, @Param("limite") int limite);

    @Query("SELECT t FROM TransmissionJpa t WHERE t.locataireId = :locataire ORDER BY t.prepareeLe DESC, t.id")
    Page<TransmissionJpa> recentes(@Param("locataire") UUID locataire, Pageable page);
}

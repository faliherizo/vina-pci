package ca.vinaitsolution.pci.transmission.infrastructure.persistance.depot;

import ca.vinaitsolution.pci.transmission.infrastructure.persistance.jpa.TransmissionJpa;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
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

    /** Suivi remplacé seulement si le statut est encore celui lu (ST-76) : compare-et-remplace, sans verrou tenu. */
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE TransmissionJpa t SET t.suivi = :suivi WHERE t.locataireId = :locataire AND t.id = :id AND t.suivi.statut = :lu")
    int remplacerSuiviSiEncore(@Param("locataire") UUID locataire, @Param("id") UUID id, @Param("suivi") TransmissionJpa.Suivi suivi,
                               @Param("lu") String lu);

    /** File filtrée sur un statut (ST-76 : déclarations à saisir à la main). */
    @Query("SELECT t FROM TransmissionJpa t WHERE t.locataireId = :locataire AND t.suivi.statut = :statut ORDER BY t.prepareeLe DESC, t.id")
    Page<TransmissionJpa> recentesDuStatut(@Param("locataire") UUID locataire, @Param("statut") String statut, Pageable page);

    /** File limitée à une destination (ST-76 : déclarations SI-SPIN seulement, sans `transmission.administrer`). */
    @Query("SELECT t FROM TransmissionJpa t WHERE t.locataireId = :locataire AND t.destination = :destination ORDER BY t.prepareeLe DESC, t.id")
    Page<TransmissionJpa> recentesVers(@Param("locataire") UUID locataire, @Param("destination") String destination, Pageable page);

    /** File filtrée sur un statut et limitée à une destination (ST-76 : déclarations SI-SPIN à saisir ou en exception). */
    @Query("SELECT t FROM TransmissionJpa t WHERE t.locataireId = :locataire AND t.suivi.statut = :statut AND t.destination = :destination "
            + "ORDER BY t.prepareeLe DESC, t.id")
    Page<TransmissionJpa> recentesDuStatutVers(@Param("locataire") UUID locataire, @Param("statut") String statut,
                                               @Param("destination") String destination, Pageable page);

    /** Déclarations d'un statut, les plus anciennes d'abord (ST-76 : reprise des déclarations à saisir). */
    @Query("SELECT t FROM TransmissionJpa t WHERE t.locataireId = :locataire AND t.suivi.statut = :statut ORDER BY t.prepareeLe, t.id")
    List<TransmissionJpa> anciennesDuStatut(@Param("locataire") UUID locataire, @Param("statut") String statut, Pageable page);
}

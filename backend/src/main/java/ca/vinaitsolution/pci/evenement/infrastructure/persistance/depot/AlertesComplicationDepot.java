package ca.vinaitsolution.pci.evenement.infrastructure.persistance.depot;

import ca.vinaitsolution.pci.evenement.infrastructure.persistance.jpa.AlertesComplicationJpa;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.UUID;

public interface AlertesComplicationDepot extends JpaRepository<AlertesComplicationJpa, UUID> {

    /** Crée la ligne du tenant sans conflit, avant sa fusion (deux désignations simultanées ne se heurtent pas à la clé). */
    @Modifying
    @Query(value = "INSERT INTO evenement.alertes_complication (locataire_id) VALUES (:locataire) ON CONFLICT (locataire_id) DO NOTHING",
            nativeQuery = true)
    void initialiser(@Param("locataire") UUID locataire);
}

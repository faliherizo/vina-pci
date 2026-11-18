package ca.vinaitsolution.pci.transmission.infrastructure.persistance.depot;

import ca.vinaitsolution.pci.transmission.infrastructure.persistance.jpa.DesignationJpa;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.UUID;

/** Clé = tenant ; la RLS reste le second rideau. */
public interface DesignationDepot extends JpaRepository<DesignationJpa, UUID> {

    /** Crée la ligne du tenant si elle manque : deux premières désignations concurrentes n'en insèrent qu'une. */
    @Modifying
    @Query(value = "INSERT INTO transmission.designation (locataire_id) VALUES (:locataire) ON CONFLICT (locataire_id) DO NOTHING", nativeQuery = true)
    void initialiser(@Param("locataire") UUID locataire);
}

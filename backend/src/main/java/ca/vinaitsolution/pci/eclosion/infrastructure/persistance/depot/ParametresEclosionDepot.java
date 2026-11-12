package ca.vinaitsolution.pci.eclosion.infrastructure.persistance.depot;

import ca.vinaitsolution.pci.eclosion.infrastructure.persistance.jpa.ParametresEclosionJpa;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.Modifying;

import java.util.UUID;

/** Une ligne par tenant (clé = tenant) ; la RLS filtre en second rideau. */
public interface ParametresEclosionDepot extends JpaRepository<ParametresEclosionJpa, UUID> {

    /** Crée la ligne vide du tenant si elle manque : deux premières désignations concurrentes n'en insèrent qu'une. */
    @Modifying
    @Query(value = "INSERT INTO eclosion.parametres (locataire_id) VALUES (:locataire) ON CONFLICT (locataire_id) DO NOTHING",
            nativeQuery = true)
    void initialiser(@Param("locataire") UUID locataire);
}

package ca.vinaitsolution.pci.alerte.infrastructure.persistance.depot;

import ca.vinaitsolution.pci.alerte.infrastructure.persistance.jpa.ParametresAlerteJpa;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.Modifying;

import java.util.UUID;

/** Clé = tenant : {@code findById} ne lit que la ligne du tenant demandé ; la RLS reste le second rideau. */
public interface ParametresAlerteDepot extends JpaRepository<ParametresAlerteJpa, UUID> {

    /** Crée la ligne vide du tenant si elle manque : deux premières désignations concurrentes n'en insèrent qu'une. */
    @Modifying
    @Query(value = "INSERT INTO alerte.parametres (locataire_id) VALUES (:locataire) ON CONFLICT (locataire_id) DO NOTHING",
            nativeQuery = true)
    void initialiser(@Param("locataire") UUID locataire);
}

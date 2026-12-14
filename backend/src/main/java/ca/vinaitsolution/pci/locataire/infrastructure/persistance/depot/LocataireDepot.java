package ca.vinaitsolution.pci.locataire.infrastructure.persistance.depot;

import ca.vinaitsolution.pci.locataire.infrastructure.persistance.jpa.LocataireJpa;
import org.springframework.data.domain.Limit;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Registre des tenants en JPQL portable (ADR 0039, ST-70 c) ; la portée (plateforme ou tenant) est posée par l'adaptateur. Le
 * fournisseur d'identité est cherché par les colonnes que la base dérive de son document, sans fonction JSON propre à un moteur.
 */
public interface LocataireDepot extends JpaRepository<LocataireJpa, UUID> {

    String TOUS = "TOUS";

    /**
     * Filtre du registre (ST-65, CA-2) : sans recherche, le motif {@code %} retient toutes les lignes (code et nom obligatoires) ; le
     * motif arrive échappé par l'adaptateur (barre oblique inverse) et en minuscules ; statut {@value #TOUS}, ACTIF ou SUSPENDU.
     */
    @Query("SELECT l FROM LocataireJpa l WHERE (LOWER(l.code) LIKE :motif ESCAPE '\\' OR LOWER(l.nom) LIKE :motif ESCAPE '\\') "
            + "AND (:statut = 'TOUS' OR (:statut = 'ACTIF' AND l.motifSuspension IS NULL) "
            + "OR (:statut = 'SUSPENDU' AND l.motifSuspension IS NOT NULL))")
    Page<LocataireJpa> filtrer(@Param("motif") String motif, @Param("statut") String statut, Pageable page);

    @Query("SELECT l.locataireId FROM LocataireJpa l WHERE l.motifSuspension IS NULL")
    Page<UUID> actifs(Pageable page);

    @Query("SELECT l.motifSuspension IS NULL FROM LocataireJpa l WHERE l.locataireId = :id")
    Optional<Boolean> estActif(@Param("id") UUID id);

    /** Lu à chaque requête (ADR 0019) : la seule colonne utile, sans les documents JSON de la ligne. */
    @Query("SELECT new ca.vinaitsolution.pci.locataire.infrastructure.persistance.depot.LocataireDepot$ModulesInactifs(l.modulesInactifs) "
            + "FROM LocataireJpa l WHERE l.locataireId = :id")
    Optional<ModulesInactifs> modulesInactifs(@Param("id") UUID id);

    /**
     * Enveloppe de la colonne tableau : un {@code String[]} rendu seul serait pris par Spring Data pour une ligne de plusieurs
     * colonnes, et le tableau perdu.
     */
    record ModulesInactifs(String[] codes) {
    }

    @Query("SELECT l.administrateurInitial = :sujet FROM LocataireJpa l WHERE l.locataireId = :id")
    Optional<Boolean> estAdministrateurInitial(@Param("id") UUID id, @Param("sujet") String sujet);

    /** Plafond de licences de l'offre souscrite (MT-10 b) ; absent sans offre ou sans plafond. */
    @Query("SELECT o.plafondLicences FROM LocataireJpa l JOIN OffreJpa o ON o.offreId = l.offreId "
            + "WHERE l.locataireId = :id AND o.plafondLicences IS NOT NULL")
    Optional<Integer> plafondLicences(@Param("id") UUID id);

    Optional<LocataireJpa> findByEmetteurAndFournisseurActifTrue(String emetteur);

    Optional<LocataireJpa> findByCodeAndMotifSuspensionIsNullAndFournisseurActifTrue(String code);

    /** Liste publique (MT-12 b) : organisations actives, à fournisseur actif, rendues visibles par l'éditeur. */
    List<LocataireJpa> findByMotifSuspensionIsNullAndFournisseurActifTrueAndVisibleAuChoixTrueOrderByNomAscCodeAsc(Limit limite);
}

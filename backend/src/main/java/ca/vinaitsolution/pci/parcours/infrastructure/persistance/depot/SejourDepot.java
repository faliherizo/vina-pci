package ca.vinaitsolution.pci.parcours.infrastructure.persistance.depot;

import ca.vinaitsolution.pci.parcours.application.vue.TypeAdmissionVue;
import ca.vinaitsolution.pci.parcours.infrastructure.persistance.enregistrement.MouvementSejourEnregistrement;
import ca.vinaitsolution.pci.parcours.infrastructure.persistance.jpa.SejourJpa;
import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Spring Data JPA (ADR 0009) : requêtes dérivées toujours filtrées par tenant ; la RLS reste le second rideau. */
public interface SejourDepot extends JpaRepository<SejourJpa, UUID> {

    Optional<SejourJpa> findByLocataireIdAndInstallationIdAndNumeroVisite(UUID locataireId, UUID installationId,
                                                                          String numeroVisite);

    Optional<SejourJpa> findByLocataireIdAndId(UUID locataireId, UUID id);

    List<SejourJpa> findFirst200ByLocataireIdAndPatientIdInOrderByAdmisLeDesc(UUID locataireId, Collection<UUID> patientIds);

    /** Séjour en cours à ce moment (ST-17) : admis au plus tard à ce moment, sorti après ou pas encore sorti ; le plus récent. */
    @Query(value = "SELECT * FROM parcours.sejour s WHERE s.locataire_id = :locataire AND s.patient_id = :patient AND s.admis_le <= :moment "
            + "AND (s.sorti_le IS NULL OR s.sorti_le > :moment) ORDER BY s.admis_le DESC LIMIT 1", nativeQuery = true)
    Optional<SejourJpa> enCoursLe(@Param("locataire") UUID locataire, @Param("patient") UUID patient, @Param("moment") LocalDateTime moment);

    /** Patients-jours (ST-03 bis) : agrégat SQL, jour d'admission compté, jour de sortie non compté, {@code apres} exclu. */
    @Query(value = "SELECT COALESCE(SUM(GREATEST(0, LEAST(COALESCE(CAST(s.sorti_le AS date), :apres), :apres) "
            + "- GREATEST(CAST(s.admis_le AS date), :debut))), 0) FROM parcours.sejour s WHERE s.locataire_id = :locataire "
            + "AND s.installation_id = :installation AND CAST(s.admis_le AS date) < :apres "
            + "AND (s.sorti_le IS NULL OR CAST(s.sorti_le AS date) > :debut)", nativeQuery = true)
    long patientsJours(@Param("locataire") UUID locataire, @Param("installation") UUID installation,
                       @Param("debut") LocalDate debut, @Param("apres") LocalDate apres);

    /** Types d'admission distincts reçus dans le tenant (ST-33), triés par système puis code ; JPQL portable, borné par l'appelant. */
    @Query("SELECT DISTINCT new ca.vinaitsolution.pci.parcours.application.vue.TypeAdmissionVue(s.clinique.typeAdmissionSysteme, "
            + "s.clinique.typeAdmissionCode) FROM SejourJpa s WHERE s.locataireId = :locataire AND s.clinique.typeAdmissionSysteme IS NOT NULL "
            + "AND s.clinique.typeAdmissionCode IS NOT NULL ORDER BY s.clinique.typeAdmissionSysteme, s.clinique.typeAdmissionCode")
    List<TypeAdmissionVue> typesAdmission(@Param("locataire") UUID locataire, Limit limite);

    /** Mouvements des séjours demandés (ST-36 b) : JPQL portable ; l'appelant découpe la liste (au plus 1 000 identifiants). */
    @Query("SELECT new ca.vinaitsolution.pci.parcours.infrastructure.persistance.enregistrement.MouvementSejourEnregistrement(s.id, "
            + "INDEX(m), m.uniteId, m.debut, m.nature, m.annuleLe) FROM SejourJpa s JOIN s.mouvements m WHERE s.locataireId = :locataire "
            + "AND s.id IN :sejours")
    List<MouvementSejourEnregistrement> mouvementsDesSejours(@Param("locataire") UUID locataire, @Param("sejours") Collection<UUID> sejours);

    /**
     * Séjours de l'installation présents sur une période (ST-36 b), par page ordonnée sur l'identifiant (curseur : le dernier lu) :
     * admis avant {@code apres}, pas encore sortis ou sortis au plus tôt le lendemain du premier jour (mêmes séjours que
     * {@link #patientsJours}) ; JPQL portable. La page bornée garde la mémoire constante quel que soit le volume (OWASP API4).
     */
    @Query("SELECT s.id FROM SejourJpa s WHERE s.locataireId = :locataire AND s.installationId = :#{#presence.installation()} "
            + "AND s.admisLe < :#{#presence.apres()} AND (s.sortiLe IS NULL OR s.sortiLe >= :#{#presence.lendemain()}) "
            + "AND s.id > :curseur ORDER BY s.id")
    List<UUID> sejoursPresents(@Param("locataire") UUID locataire, @Param("presence") Presence presence, @Param("curseur") UUID curseur,
                               Limit limite);

    /** Installation et fenêtre d'une lecture des présences : admis avant {@code apres}, sortis au plus tôt le {@code lendemain}. */
    record Presence(UUID installation, LocalDateTime apres, LocalDateTime lendemain) {
    }
}

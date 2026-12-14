package ca.vinaitsolution.pci.patient.infrastructure.persistance.depot;

import ca.vinaitsolution.pci.patient.infrastructure.persistance.jpa.IdentifiantPatientJpa;
import ca.vinaitsolution.pci.patient.infrastructure.persistance.jpa.PatientJpa;
import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Identifiants des patients (ST-70 d) : toujours lus dans le tenant ; jamais modifiés après insertion. */
public interface IdentifiantPatientDepot extends JpaRepository<IdentifiantPatientJpa, PatientJpa.Cle> {

    List<IdentifiantPatientJpa> findByLocataireIdAndPatientIdOrderByTypeIdentifiantIdAscIdAsc(UUID locataireId, UUID patientId);

    Optional<IdentifiantPatientJpa> findByLocataireIdAndPatientIdAndId(UUID locataireId, UUID patientId, UUID id);

    /** Lot suivant par ordre d'identifiant, après le dernier lu (export de portabilité, MT-09 a). */
    List<IdentifiantPatientJpa> findByLocataireIdAndIdGreaterThanOrderByIdAsc(UUID locataireId, UUID apres, Limit limite);

    /** Numéro de dossier d'une installation (H-7) : le plus ancien, à égalité le plus petit identifiant. */
    Optional<IdentifiantPatientJpa> findFirstByLocataireIdAndPatientIdAndInstallationIdOrderByCreeLeAscIdAsc(
            UUID locataireId, UUID patientId, UUID installationId);
}

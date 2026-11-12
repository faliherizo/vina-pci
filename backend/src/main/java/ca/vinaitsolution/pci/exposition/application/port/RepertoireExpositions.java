package ca.vinaitsolution.pci.exposition.application.port;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Port publié aux autres modules (ST-03 bis) : critère d'exposition de la surveillance. Types neutres seulement. */
public interface RepertoireExpositions {

    /** Borne des expositions lues pour un patient : au-delà, les plus anciennes sont ignorées (ADR de ST-03 bis). */
    int BORNE = 200;

    /** Exposition vue d'un autre module : type, début, fin éventuelle. */
    record ExpositionObservee(UUID type, LocalDateTime debut, Optional<LocalDateTime> fin) {
    }

    /** Catalogue des types d'exposition désigné par le tenant (UUID textuel), s'il l'est. */
    Optional<String> catalogueTypes(LocataireId locataire);

    /** Expositions du patient (UUID textuel) commencées au plus tard à ce moment, les plus récentes d'abord, bornées. */
    List<ExpositionObservee> commenceesAvant(LocataireId locataire, String patientId, LocalDateTime moment);
}

package ca.vinaitsolution.pci.precaution.application.vue;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

/**
 * Précaution d'un patient : valeurs du tenant par identifiant ; levée absente tant qu'elle est active ; origine présente pour une
 * précaution reprise du système maison avec ses notes ou son prélèvement (ST-54).
 */
public record PrecautionVue(UUID id, UUID patientId, UUID installationId, UUID typeId, UUID motifId, LocalDateTime debut,
                            Optional<LeveeVue> levee, Optional<Origine> origine) {

    public record LeveeVue(LocalDateTime fin, UUID motifLeveeId) {
    }

    /** Notes complémentaires et prélèvement d'origine (date, résultat) ; aucune valeur dans un toString(). */
    public record Origine(Optional<String> notes, Optional<LocalDate> prelevementLe, Optional<String> resultat) {

        @Override
        public String toString() {
            return "Origine[***]";
        }
    }
}

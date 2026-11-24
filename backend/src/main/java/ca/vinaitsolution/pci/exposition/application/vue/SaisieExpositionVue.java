package ca.vinaitsolution.pci.exposition.application.vue;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/** Saisie d'une exposition (règle 1) ; une valeur absente est refusée sur son champ. Précisions d'intervention facultatives (ST-21). */
public record SaisieExpositionVue(Optional<UUID> type, Optional<UUID> installation, Optional<LocalDateTime> debut, PrecisionsSaisies precisions) {

    public SaisieExpositionVue {
        Objects.requireNonNull(precisions, "precisions");
    }

    /** Saisie sans précision d'intervention. */
    public SaisieExpositionVue(Optional<UUID> type, Optional<UUID> installation, Optional<LocalDateTime> debut) {
        this(type, installation, debut, PrecisionsSaisies.AUCUNE);
    }

    /** Chirurgien (code, nom) et type de chirurgie saisis ; un texte vide vaut absence. */
    public record PrecisionsSaisies(Optional<String> chirurgienCode, Optional<String> chirurgienNom, Optional<String> typeChirurgie) {

        public static final PrecisionsSaisies AUCUNE = new PrecisionsSaisies(Optional.empty(), Optional.empty(), Optional.empty());
    }
}

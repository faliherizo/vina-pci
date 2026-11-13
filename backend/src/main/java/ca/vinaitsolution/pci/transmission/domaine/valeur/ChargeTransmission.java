package ca.vinaitsolution.pci.transmission.domaine.valeur;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * Charge minimisée d'une transmission (ST-07 a, règle 2) : identifiants internes du cas, du programme, de l'installation et de l'état,
 * date de début et moment de la décision. Aucun nom ni identifiant de patient.
 */
public record ChargeTransmission(UUID cas, UUID programme, Optional<UUID> installation, LocalDate debut, UUID etat, Instant decideLe) {

    public ChargeTransmission {
        Objects.requireNonNull(cas, "cas");
        Objects.requireNonNull(programme, "programme");
        Objects.requireNonNull(installation, "installation");
        Objects.requireNonNull(debut, "debut");
        Objects.requireNonNull(etat, "etat");
        Objects.requireNonNull(decideLe, "decideLe");
    }
}

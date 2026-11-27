package ca.vinaitsolution.pci.transmission.domaine.valeur;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * Mouvement de portage à renvoyer au système d'admission (ST-28, A.4.3) : portage, patient, agent (valeur du catalogue désigné),
 * installation du séjour en cours (absente hors séjour), mouvement, date du mouvement et moment du signalement.
 */
public record ChargePortage(UUID portage, UUID patientId, UUID agent, Optional<UUID> installation, Mouvement mouvement, LocalDate date,
                            Instant survenuLe) implements Charge {

    /** Début ou fin du portage. */
    public enum Mouvement {
        DEBUT,
        FIN
    }

    public ChargePortage {
        Objects.requireNonNull(portage, "portage");
        Objects.requireNonNull(patientId, "patientId");
        Objects.requireNonNull(agent, "agent");
        Objects.requireNonNull(installation, "installation");
        Objects.requireNonNull(mouvement, "mouvement");
        Objects.requireNonNull(date, "date");
        Objects.requireNonNull(survenuLe, "survenuLe");
    }

    @Override
    public Nature nature() {
        return Nature.PORTAGE;
    }

    @Override
    public UUID objet() {
        return portage;
    }

    @Override
    public Optional<UUID> patient() {
        return Optional.of(patientId);
    }
}

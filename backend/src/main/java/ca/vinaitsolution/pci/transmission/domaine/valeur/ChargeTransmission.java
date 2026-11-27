package ca.vinaitsolution.pci.transmission.domaine.valeur;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * Charge minimisée d'une transmission (ST-07 a, règle 2) : identifiants internes du cas, du patient (ST-07 c), du programme, de
 * l'installation et de l'état, date de début et moment de la décision. Aucun nom, aucune date de naissance, aucun identifiant de
 * patient (dossier, NAM) : ces données sont lues au moment de l'envoi. Patient absent : transmission préparée avant ST-07 c.
 */
public record ChargeTransmission(UUID cas, Optional<UUID> patient, UUID programme, Optional<UUID> installation, LocalDate debut, UUID etat,
                                 Instant decideLe) implements Charge {

    public ChargeTransmission {
        Objects.requireNonNull(cas, "cas");
        patient = patient == null ? Optional.empty() : patient;
        Objects.requireNonNull(programme, "programme");
        Objects.requireNonNull(installation, "installation");
        Objects.requireNonNull(debut, "debut");
        Objects.requireNonNull(etat, "etat");
        Objects.requireNonNull(decideLe, "decideLe");
    }

    @Override
    public Nature nature() {
        return Nature.CAS;
    }

    @Override
    public UUID objet() {
        return cas;
    }
}

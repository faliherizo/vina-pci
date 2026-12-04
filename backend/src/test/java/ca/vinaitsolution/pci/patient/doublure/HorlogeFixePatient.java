package ca.vinaitsolution.pci.patient.doublure;

import ca.vinaitsolution.pci.commun.application.port.Horloge;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;

/** Horloge arrêtée à un instant donné. */
public record HorlogeFixePatient(Instant instant) implements Horloge {

    @Override
    public Instant maintenant() {
        return instant;
    }

    @Override
    public LocalDate aujourdhui() {
        return LocalDate.ofInstant(instant, ZoneOffset.UTC);
    }
}

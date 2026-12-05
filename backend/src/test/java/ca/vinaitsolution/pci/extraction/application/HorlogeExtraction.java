package ca.vinaitsolution.pci.extraction.application;

import ca.vinaitsolution.pci.commun.application.port.Horloge;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;

/** Horloge réglable des tests du module extraction. */
final class HorlogeExtraction implements Horloge {

    private Instant instant;

    HorlogeExtraction(Instant instant) {
        this.instant = instant;
    }

    void regler(Instant nouvelInstant) {
        instant = nouvelInstant;
    }

    @Override
    public Instant maintenant() {
        return instant;
    }

    @Override
    public LocalDate aujourdhui() {
        return LocalDate.ofInstant(instant, ZoneOffset.UTC);
    }
}

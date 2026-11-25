package ca.vinaitsolution.pci.mortalite.application;

import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.mortalite.doublure.MortaliteFabrique;

import java.time.Instant;
import java.time.LocalDate;

/** Horloge fixée au 2 novembre 2026 pour les tests du module mortalite. */
final class HorlogeMortalite implements Horloge {

    static final LocalDate AUJOURDHUI = LocalDate.parse("2026-11-02");

    @Override
    public Instant maintenant() {
        return MortaliteFabrique.MAINTENANT;
    }

    @Override
    public LocalDate aujourdhui() {
        return AUJOURDHUI;
    }
}

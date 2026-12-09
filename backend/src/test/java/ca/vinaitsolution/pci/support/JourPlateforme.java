package ca.vinaitsolution.pci.support;

import java.time.LocalDate;
import java.time.ZoneId;

/**
 * Jour civil de la plateforme ({@code pci.fuseau-horaire}) : l'API juge « aujourd'hui » dans ce fuseau, pas dans celui de la machine de
 * test. Entre minuit UTC et minuit à Montréal, {@code LocalDate.now()} d'un exécuteur de CI en UTC donne déjà le lendemain, qu'une date
 * de début de cas refuse comme future.
 */
public final class JourPlateforme {

    public static final ZoneId FUSEAU = ZoneId.of("America/Toronto");

    private JourPlateforme() {
    }

    public static LocalDate aujourdhui() {
        return LocalDate.now(FUSEAU);
    }
}

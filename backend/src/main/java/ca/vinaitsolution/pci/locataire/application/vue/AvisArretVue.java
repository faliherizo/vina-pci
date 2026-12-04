package ca.vinaitsolution.pci.locataire.application.vue;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Avis d'arrêt planifié vu par la console (ST-41) : contenu, tenants visés, publication et retrait éventuel. */
public record AvisArretVue(UUID id, Periode periode, Message message, Cible cible, Instant publieLe, Optional<Instant> retireLe) {

    /** Début et fin de l'arrêt. */
    public record Periode(Instant debut, Instant fin) {
    }

    /** Message du bandeau, en français et en anglais. */
    public record Message(String francais, String anglais) {
    }

    /** Tous les tenants, ou ceux désignés (triés). */
    public record Cible(boolean estTousLesLocataires, List<UUID> locataires) {

        public Cible {
            locataires = List.copyOf(locataires);
        }
    }
}

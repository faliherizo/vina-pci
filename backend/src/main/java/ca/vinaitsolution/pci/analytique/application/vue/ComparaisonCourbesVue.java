package ca.vinaitsolution.pci.analytique.application.vue;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Courbes comparées (ST-35) : une série par courbe, dans l'ordre d'affichage ; toutes comptent le même nombre de points, comparés
 * par rang.
 */
public record ComparaisonCourbesVue(UUID programmeId, String mode, String granularite, List<Serie> series) {

    public ComparaisonCourbesVue {
        series = List.copyOf(series);
    }

    /** Une courbe : installation (vide : toute la portée), bornes de sa période et ses pas. */
    public record Serie(Optional<UUID> installationId, LocalDate debut, LocalDate fin, List<CourbeVue.Point> points) {

        public Serie {
            points = List.copyOf(points);
        }
    }
}

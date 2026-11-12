package ca.vinaitsolution.pci.alerte.application.vue;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

/** Portage d'un patient ; {@code levee} vide : actif depuis son début. */
public record PortageVue(UUID id, UUID agentId, LocalDate debut, Optional<UUID> casId, Declaration declaration,
                         Optional<Levee> levee) {

    public record Declaration(String auteur, Instant le) {
    }

    public record Levee(LocalDate fin, UUID motifId, String auteur) {
    }
}

package ca.vinaitsolution.pci.mortalite.application.vue;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/** Ligne du rapport de mortalité (A.4.8) : le décès, le statut de porteur, les diagnostics des 30 jours et l'association à une IN. */
public record LigneMortaliteVue(DecesVue deces, List<Portage> portages, List<Diagnostic> diagnostics, boolean estAssocie) {

    public LigneMortaliteVue {
        portages = List.copyOf(portages);
        diagnostics = List.copyOf(diagnostics);
    }

    /** Portage actif le jour du décès (H-6). */
    public record Portage(UUID agentId, LocalDate debut) {
    }

    /** Cas du patient débuté dans la fenêtre du décès (H-5). */
    public record Diagnostic(UUID casId, UUID programmeId, LocalDate debut, boolean estNosocomial) {
    }
}

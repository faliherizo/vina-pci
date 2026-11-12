package ca.vinaitsolution.pci.eclosion.application.vue;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Ligne du registre des éclosions ; {@code fin} vide : ouverte. */
public record EclosionVue(UUID id, String numero, Classement classement, Periode periode, List<UUID> lieux, int nombreCas) {

    public EclosionVue {
        lieux = List.copyOf(lieux);
    }

    public record Classement(UUID categorieId, Optional<UUID> agentId) {
    }

    public record Periode(LocalDate debut, Optional<LocalDate> fin) {
    }
}

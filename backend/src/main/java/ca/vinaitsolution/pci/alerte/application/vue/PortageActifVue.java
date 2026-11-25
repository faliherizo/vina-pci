package ca.vinaitsolution.pci.alerte.application.vue;

import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

/** Portage actif d'un patient publié aux autres modules (ST-22) : agent pathogène et début. */
public record PortageActifVue(UUID portageId, UUID agentId, LocalDate debut) {

    public PortageActifVue {
        Objects.requireNonNull(portageId, "portageId");
        Objects.requireNonNull(agentId, "agentId");
        Objects.requireNonNull(debut, "debut");
    }
}

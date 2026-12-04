package ca.vinaitsolution.pci.organisation.application.vue;

import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/** Unité de soins publiée ; {@code clienteleId} (ST-36 b) : valeur du catalogue des clientèles désigné, vide si non attribuée. */
public record UniteVue(UUID id, UUID installationId, String code, String nom, Optional<UUID> clienteleId) {

    public UniteVue {
        Objects.requireNonNull(clienteleId, "clienteleId");
    }
}

package ca.vinaitsolution.pci.organisation.application.vue;

import java.util.Map;
import java.util.UUID;

/** Clientèle proposée par le catalogue désigné du tenant (ST-36 b) ; seules celles en vigueur s'attribuent à une unité. */
public record ClienteleVue(UUID id, String code, Map<String, String> libelles, boolean estEnVigueur) {

    public ClienteleVue {
        libelles = Map.copyOf(libelles);
    }
}

package ca.vinaitsolution.pci.parcours.application.vue;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Séjour avec sa chronologie (ST-04). */
public record SejourVue(UUID id, UUID installationId, String numeroVisite, LocalDateTime admisLe,
                        Optional<LocalDateTime> sortiLe, List<MouvementVue> mouvements) {

    public SejourVue {
        mouvements = List.copyOf(mouvements);
    }

    public record MouvementVue(UUID uniteId, LocalDateTime debut, String nature) {
    }
}

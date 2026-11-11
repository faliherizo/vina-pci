package ca.vinaitsolution.pci.parcours.api.dto;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/** {@code sortiLe} absent (null) tant que le séjour est ouvert. */
public record SejourReponse(UUID id, UUID installationId, String numeroVisite, LocalDateTime admisLe, LocalDateTime sortiLe,
                            List<MouvementReponse> mouvements) {

    public record MouvementReponse(UUID uniteId, LocalDateTime debut, String nature) {
    }
}

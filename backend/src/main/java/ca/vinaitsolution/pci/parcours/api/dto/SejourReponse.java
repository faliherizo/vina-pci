package ca.vinaitsolution.pci.parcours.api.dto;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * {@code sortiLe} et {@code uniteCouranteId} sont calculés sur les mouvements effectifs : absents (null) respectivement tant que
 * le séjour est ouvert et après la sortie. Un mouvement annulé (A12, A13) reste listé avec {@code annuleLe}.
 */
public record SejourReponse(UUID id, UUID installationId, String numeroVisite, LocalDateTime admisLe, LocalDateTime sortiLe,
                            UUID uniteCouranteId, List<MouvementReponse> mouvements) {

    /** {@code annuleLe} est absent (null) pour un mouvement effectif. */
    public record MouvementReponse(UUID uniteId, LocalDateTime debut, String nature, LocalDateTime annuleLe) {
    }
}

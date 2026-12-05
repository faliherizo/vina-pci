package ca.vinaitsolution.pci.extraction.api.dto;

import java.time.Instant;
import java.util.UUID;

/** Clé complète, rendue une seule fois : à coller dans Excel ou Power BI. */
public record CleEmiseReponse(UUID id, String cle, Instant expireLe) {

    @Override
    public String toString() {
        return "CleEmiseReponse[id=" + id + ", cle=***, expireLe=" + expireLe + "]";
    }
}

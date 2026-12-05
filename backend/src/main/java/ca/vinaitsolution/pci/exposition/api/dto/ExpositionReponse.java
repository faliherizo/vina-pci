package ca.vinaitsolution.pci.exposition.api.dto;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.UUID;

/** Exposition d'un patient ; {@code fin} nulle : en place ; {@code patientId} : dossier d'origine (vue consolidée, ST-38 b). */
public record ExpositionReponse(UUID id, UUID patientId, UUID typeId, UUID installationId, LocalDateTime debut, LocalDateTime fin, String provenance,
                                String declarePar, Instant declareLe, PrecisionsReponse precisions) {

    /** Précisions d'intervention (ST-21) ; champs nuls : non saisis. */
    public record PrecisionsReponse(String chirurgienCode, String chirurgienNom, String typeChirurgie) {
    }
}

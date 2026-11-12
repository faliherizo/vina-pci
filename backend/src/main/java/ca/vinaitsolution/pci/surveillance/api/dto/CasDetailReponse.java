package ca.vinaitsolution.pci.surveillance.api.dto;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/** Un cas et l'historique de ses décisions, de la plus ancienne à la plus récente (CA-8). */
public record CasDetailReponse(CasReponse cas, List<DecisionReponse> decisions) {

    /** {@code numeroVersion} : version de définition appliquée, nulle pour un cas déclaré. */
    public record DecisionReponse(UUID id, UUID departId, UUID arriveeId, UUID motifId, String auteur, Instant decideLe,
                                  Integer numeroVersion) {
    }
}

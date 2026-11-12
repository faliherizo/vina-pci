package ca.vinaitsolution.pci.surveillance.api.dto;

import java.util.List;
import java.util.UUID;

/** État initial et transitions du workflow des cas ; valeurs du catalogue des états désigné. */
public record ReglesWorkflowDemande(UUID etatInitialId, List<TransitionDemande> transitions) {

    public record TransitionDemande(UUID departId, UUID arriveeId) {
    }
}

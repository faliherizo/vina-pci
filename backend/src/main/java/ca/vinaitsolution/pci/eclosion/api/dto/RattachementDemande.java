package ca.vinaitsolution.pci.eclosion.api.dto;

import java.util.UUID;

/** Cas à rattacher et justification (règle 2). */
public record RattachementDemande(UUID casId, String justification) {
}

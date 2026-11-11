package ca.vinaitsolution.pci.precaution.api.dto;

import java.time.LocalDateTime;
import java.util.UUID;

/** {@code motifLevee} : identifiant d'une valeur du catalogue des motifs de levée ; absent → 400 sur ce champ (CA-2). */
public record LeveePrecautionDemande(LocalDateTime fin, UUID motifLevee) {
}

package ca.vinaitsolution.pci.analytique.api.dto;

import java.util.List;
import java.util.UUID;

/** Formule saisie : programme, états retenus, dénominateur (PATIENTS_JOURS ou EXPOSITION), type d'exposition, multiplicateur. */
public record FormuleDemande(UUID programmeId, List<UUID> etats, String denominateur, UUID typeExpositionId, Integer multiplicateur) {
}

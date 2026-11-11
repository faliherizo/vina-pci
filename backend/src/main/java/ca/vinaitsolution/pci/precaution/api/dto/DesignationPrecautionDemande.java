package ca.vinaitsolution.pci.precaution.api.dto;

import java.util.UUID;

/** Un catalogue absent (null) retire sa désignation. */
public record DesignationPrecautionDemande(UUID catalogueTypesId, UUID catalogueMotifsId, UUID catalogueMotifsLeveeId) {
}

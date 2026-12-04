package ca.vinaitsolution.pci.organisation.api.dto;

import java.util.List;
import java.util.UUID;

/**
 * {@code catalogueTypesInstallationId} et {@code catalogueClientelesId} (ST-36 b) sont absents (null) tant que le tenant n'a désigné
 * aucun catalogue pour ce rôle.
 */
public record ParametresOrganisationReponse(UUID catalogueTypesInstallationId, UUID catalogueClientelesId,
                                            List<CatalogueDisponibleReponse> catalogues) {
}

package ca.vinaitsolution.pci.eclosion.api.dto;

import java.util.UUID;

/** Catalogues désignés par le tenant (nuls : non désignés). */
public record CataloguesEclosionDemande(UUID catalogueCategoriesId, UUID catalogueAgentsId, UUID catalogueMesuresId,
                                        UUID catalogueProgrammesId) {
}

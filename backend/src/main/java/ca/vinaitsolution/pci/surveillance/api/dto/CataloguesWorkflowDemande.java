package ca.vinaitsolution.pci.surveillance.api.dto;

import java.util.UUID;

/** Catalogues des états et des motifs de décision désignés par le tenant (nuls : aucun). */
public record CataloguesWorkflowDemande(UUID catalogueEtatsId, UUID catalogueMotifsId) {
}

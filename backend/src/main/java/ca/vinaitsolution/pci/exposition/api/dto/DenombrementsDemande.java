package ca.vinaitsolution.pci.exposition.api.dto;

import java.util.List;

/** Modes de dénombrement du tenant, remplacés en bloc. */
public record DenombrementsDemande(List<DenombrementDemande> denombrements) {
}
